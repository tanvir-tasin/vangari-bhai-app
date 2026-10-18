import enum
import uuid
from datetime import datetime

from sqlalchemy import Boolean, DateTime, Enum, ForeignKey, Integer, String, Text
from sqlalchemy.dialects.postgresql import JSONB
from sqlalchemy.orm import Mapped, mapped_column, relationship

from database import Base


class UserRole(str, enum.Enum):
    SELLER = "SELLER"
    COLLECTOR = "COLLECTOR"


class PostStatus(str, enum.Enum):
    AVAILABLE = "AVAILABLE"
    RESERVED = "RESERVED"
    COLLECTED = "COLLECTED"


class OfferStatus(str, enum.Enum):
    PENDING = "PENDING"
    ACCEPTED = "ACCEPTED"
    DECLINED = "DECLINED"


def new_id() -> str:
    return str(uuid.uuid4())


class User(Base):
    __tablename__ = "users"

    id: Mapped[str] = mapped_column(String(36), primary_key=True, default=new_id)
    name: Mapped[str] = mapped_column(String(120), nullable=False)
    phone: Mapped[str] = mapped_column(String(32), unique=True, nullable=False)
    role: Mapped[UserRole] = mapped_column(Enum(UserRole, name="user_role"), nullable=False)
    kyc_verified: Mapped[bool] = mapped_column(Boolean, default=False, nullable=False)
    nid_number: Mapped[str | None] = mapped_column(String(64), nullable=True)
    rating: Mapped[int] = mapped_column(Integer, default=0, nullable=False)
    completed_pickups: Mapped[int] = mapped_column(Integer, default=0, nullable=False)
    area_zone: Mapped[str | None] = mapped_column(String(120), nullable=True)


class Campaign(Base):
    __tablename__ = "campaigns"

    id: Mapped[str] = mapped_column(String(36), primary_key=True, default=new_id)
    title: Mapped[str] = mapped_column(String(160), nullable=False)
    hashtag: Mapped[str] = mapped_column(String(100), unique=True, nullable=False)
    area: Mapped[str] = mapped_column(String(120), nullable=False)
    participant_count: Mapped[int] = mapped_column(Integer, default=0, nullable=False)
    end_date: Mapped[datetime] = mapped_column(DateTime(timezone=True), nullable=False)


class ScrapPost(Base):
    __tablename__ = "scrap_posts"

    id: Mapped[str] = mapped_column(String(36), primary_key=True, default=new_id)
    seller_id: Mapped[str] = mapped_column(ForeignKey("users.id"), nullable=False, index=True)
    description: Mapped[str] = mapped_column(Text, nullable=False)
    categories: Mapped[list[str]] = mapped_column(JSONB, nullable=False)
    weight_range: Mapped[str] = mapped_column(String(32), nullable=False)
    fuzzy_location: Mapped[str] = mapped_column(String(180), nullable=False)
    exact_address_encrypted: Mapped[str | None] = mapped_column(Text, nullable=True)
    status: Mapped[PostStatus] = mapped_column(Enum(PostStatus, name="post_status"), default=PostStatus.AVAILABLE, nullable=False, index=True)
    campaign_id: Mapped[str | None] = mapped_column(ForeignKey("campaigns.id"), nullable=True)
    accepted_collector_id: Mapped[str | None] = mapped_column(ForeignKey("users.id"), nullable=True)
    handover_pin: Mapped[str | None] = mapped_column(String(4), nullable=True)
    reserved_until: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=datetime.utcnow, nullable=False)

    seller = relationship("User", foreign_keys=[seller_id])
    accepted_collector = relationship("User", foreign_keys=[accepted_collector_id])
    campaign = relationship("Campaign")
    offers = relationship("PickupOffer", back_populates="post", cascade="all, delete-orphan")


class PickupOffer(Base):
    __tablename__ = "pickup_offers"

    id: Mapped[str] = mapped_column(String(36), primary_key=True, default=new_id)
    post_id: Mapped[str] = mapped_column(ForeignKey("scrap_posts.id"), nullable=False, index=True)
    collector_id: Mapped[str] = mapped_column(ForeignKey("users.id"), nullable=False, index=True)
    proposed_time: Mapped[datetime] = mapped_column(DateTime(timezone=True), nullable=False)
    offered_rate_note: Mapped[str] = mapped_column(String(300), nullable=False)
    voice_note_url: Mapped[str | None] = mapped_column(String(500), nullable=True)
    status: Mapped[OfferStatus] = mapped_column(Enum(OfferStatus, name="offer_status"), default=OfferStatus.PENDING, nullable=False)

    post = relationship("ScrapPost", back_populates="offers")
    collector = relationship("User")

