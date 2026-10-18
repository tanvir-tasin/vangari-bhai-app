# Vangari Bhai - Android Kotlin Architecture & Rules
Hyperlocal P2P scrap marketplace & community campaign app ("Bikroy for Scrap") in Dhaka, Bangladesh.

## 1. Tech Stack
- Frontend: Native Android, Kotlin, Jetpack Compose, Material 3, Coroutines & Flow, Retrofit/Ktor.
- Backend: FastAPI, SQLAlchemy, PostgreSQL (with local Room DB fallback / Mock Repository).

## 2. Strictly Two User Roles
- `SELLER` (Households): Posts scrap listings, links posts to Community Campaigns, reviews Collector offers, unlocks exact gate address in chat, and verifies the 4-Digit Handover PIN.
- `COLLECTOR` (Admin-Verified Buyers): Displays a cyan "Admin Verified KYC ✓" shield, browses available scrap, posts voice/text comments, and sends formal Pickup Offers.

## 3. Strict 3-State Post Lifecycle
1. `AVAILABLE` (#10B981 Emerald): Open on timeline; Collectors can send Pickup Offers.
2. `RESERVED` (#F59E0B Amber): Seller accepted 1 Collector; locks post for others, starts 3-hour countdown, unlocks private Deal Chat & 4-Digit Security PIN.
3. `COLLECTED` (#64748B Slate): Handover completed via 4-Digit PIN verification.

## 4. Design System Tokens (Material 3 Dark Theme)
- Window Background: `#090D0C`
- Elevated Card Surface: `#111917` (Surface variant, 16dp corner radius)
- Primary Eco Accent: `#10B981` to `#34D399`
- Collector KYC Trust Accent: `#38BDF8` (Electric Cyan)
- Safety Alert Accent: `#F43F5E` (Coral Red)

## 5. Git & GitHub Auto-Push Rules
- Ensure a root `.gitignore` ignoring build folders, `.gradle/`, local properties, and system files.
- At the end of EVERY completed step, automatically run `git add . && git commit -m "<semantic message>" && git push origin main`.