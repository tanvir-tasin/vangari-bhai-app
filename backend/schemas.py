from datetime import datetime

from pydantic import BaseModel, ConfigDict, Field

from models import OfferStatus, PostStatus, UserRole


class PostCreate(BaseModel):
    seller_id: str
    description: str = Field(min_length=1, max_length=5000)
    categories: list[str] = Field(min_length=1)
    weight_range: str
    fuzzy_location: str
    exact_address_encrypted: str | None = None
    campaign_id: str | None = None


class PostRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: str
    seller_id: str
    description: str
    categories: list[str]
    weight_range: str
    fuzzy_location: str
    status: PostStatus
    campaign_id: str | None
    accepted_collector_id: str | None
    reserved_until: datetime | None
    created_at: datetime


class PickupOfferCreate(BaseModel):
    collector_id: str
    proposed_time: datetime
    offered_rate_note: str = Field(min_length=1, max_length=300)
    voice_note_url: str | None = None


class PickupOfferRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: str
    post_id: str
    collector_id: str
    proposed_time: datetime
    offered_rate_note: str
    voice_note_url: str | None
    status: OfferStatus


class AcceptOfferRequest(BaseModel):
    seller_id: str


class VerifyPinRequest(BaseModel):
    pin: str = Field(pattern=r"^\d{4}$")


class KycApprovalRequest(BaseModel):
    kyc_verified: bool = True


class UserRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: str
    name: str
    phone: str
    role: UserRole
    kyc_verified: bool
    rating: int
    completed_pickups: int
    area_zone: str | None

