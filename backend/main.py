import secrets
from contextlib import asynccontextmanager
from datetime import datetime, timedelta, timezone

from fastapi import Depends, FastAPI, HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from database import Base, engine, get_db
from models import OfferStatus, PickupOffer, PostStatus, ScrapPost, User, UserRole
from schemas import (
    AcceptOfferRequest,
    KycApprovalRequest,
    PickupOfferCreate,
    PickupOfferRead,
    PostCreate,
    PostRead,
    UserRead,
    VerifyPinRequest,
)


@asynccontextmanager
async def lifespan(_: FastAPI):
    Base.metadata.create_all(bind=engine)
    yield


app = FastAPI(title="Vangari Bhai API", version="0.1.0", lifespan=lifespan)


def get_post_or_404(post_id: str, db: Session) -> ScrapPost:
    post = db.get(ScrapPost, post_id)
    if post is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Scrap post not found")
    return post


def sanitize_post_payload(payload: PostCreate) -> PostCreate:
    """Photo metadata is stripped client-side; this API persists only privacy-safe listing fields."""
    return payload.model_copy(update={"categories": [category.strip() for category in payload.categories if category.strip()]})


@app.get("/posts", response_model=list[PostRead])
def list_posts(db: Session = Depends(get_db)):
    return db.scalars(select(ScrapPost).order_by(ScrapPost.created_at.desc())).all()


@app.post("/posts", response_model=PostRead, status_code=status.HTTP_201_CREATED)
def create_post(payload: PostCreate, db: Session = Depends(get_db)):
    payload = sanitize_post_payload(payload)
    seller = db.get(User, payload.seller_id)
    if seller is None or seller.role != UserRole.SELLER:
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="Only sellers can create scrap posts")
    post = ScrapPost(**payload.model_dump(), status=PostStatus.AVAILABLE)
    db.add(post)
    db.commit()
    db.refresh(post)
    return post


@app.post("/posts/{post_id}/offers", response_model=PickupOfferRead, status_code=status.HTTP_201_CREATED)
def create_pickup_offer(post_id: str, payload: PickupOfferCreate, db: Session = Depends(get_db)):
    post = get_post_or_404(post_id, db)
    collector = db.get(User, payload.collector_id)
    if collector is None or collector.role != UserRole.COLLECTOR or not collector.kyc_verified:
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="Only KYC-verified collectors can send pickup offers")
    if post.status != PostStatus.AVAILABLE:
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="This post is no longer available")
    offer = PickupOffer(post_id=post.id, **payload.model_dump())
    db.add(offer)
    db.commit()
    db.refresh(offer)
    return offer


@app.post("/posts/{post_id}/accept-offer/{offer_id}", response_model=PostRead)
def accept_offer(post_id: str, offer_id: str, payload: AcceptOfferRequest, db: Session = Depends(get_db)):
    post = get_post_or_404(post_id, db)
    if post.seller_id != payload.seller_id:
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="Only the listing seller can accept an offer")
    offer = db.get(PickupOffer, offer_id)
    if offer is None or offer.post_id != post.id:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Pickup offer not found")
    if post.status != PostStatus.AVAILABLE:
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Post is already locked or collected")
    post.status = PostStatus.RESERVED
    post.accepted_collector_id = offer.collector_id
    post.handover_pin = f"{secrets.randbelow(10_000):04d}"
    post.reserved_until = datetime.now(timezone.utc) + timedelta(hours=3)
    offer.status = OfferStatus.ACCEPTED
    db.commit()
    db.refresh(post)
    return post


@app.post("/posts/{post_id}/verify-pin", response_model=PostRead)
def verify_pin(post_id: str, payload: VerifyPinRequest, db: Session = Depends(get_db)):
    post = get_post_or_404(post_id, db)
    if post.status != PostStatus.RESERVED or post.accepted_collector_id is None:
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Post has no active reserved deal")
    if post.reserved_until is not None and post.reserved_until < datetime.now(timezone.utc):
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Reserved deal has expired")
    if not secrets.compare_digest(payload.pin, post.handover_pin or ""):
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Invalid handover PIN")
    collector = db.get(User, post.accepted_collector_id)
    if collector is None:
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Accepted collector not found")
    post.status = PostStatus.COLLECTED
    collector.completed_pickups += 1
    db.commit()
    db.refresh(post)
    return post


@app.patch("/admin/collectors/{collector_id}/verify-kyc", response_model=UserRead)
def verify_collector_kyc(collector_id: str, payload: KycApprovalRequest, db: Session = Depends(get_db)):
    collector = db.get(User, collector_id)
    if collector is None or collector.role != UserRole.COLLECTOR:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Collector not found")
    collector.kyc_verified = payload.kyc_verified
    db.commit()
    db.refresh(collector)
    return collector
