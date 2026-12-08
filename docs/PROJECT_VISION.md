# 4mulaShift Project Vision

**Status:** Directional product vision, not a commitment that these features are implemented.
**Last updated:** 2026-12-08

## 1. Purpose

4mulaShift aims to make moving and related relocation services easier to plan through one customer journey. The long-term direction may include moving, delivery, accommodation, marketplace and home-service workflows, supported by reliable request, matching and transaction foundations.

The current product is an early moving-request demo. Future ideas below must not be presented as live capabilities until built and verified.

## 2. Current product

The deployed demo currently supports:

- Customer registration, sign-in and saved move-request history.
- Active service-city lookup and a responsive pickup/destination State/City form.
- Browser geolocation to put the user's coordinates in the pickup address, with permission.
- A rule-based vehicle recommendation from entered cargo volume and weight.
- PostgreSQL persistence for customer requests.

The demo currently has one active sample city: Mathura, Uttar Pradesh. This does not confirm real-world service availability. A saved request is not yet a vendor allocation, booking, payment or delivery confirmation. GPS coordinates are not converted to a place name; the user selects from configured service cities.

The public demo is a learning environment. Use test data only.

## 3. Product principles

- **Safety before automation:** booking, payment and other state-changing operations must remain deterministic, validated and auditable.
- **AI assists; customers decide:** AI-generated estimates are suggestions that customers can inspect and correct.
- **Human fallback:** when AI is unavailable or uncertain, users can complete the flow manually.
- **Privacy by design:** request only data needed for a clear purpose, explain image/location use, restrict access and define retention before collecting it.
- **Evidence before expansion:** measure accuracy, service quality and operational readiness before making recommendations or coverage claims.
- **Keep the architecture proportional:** evolve the existing Spring Boot modular monolith first; add separate services only when requirements and measured load justify them.

## 4. Future capability tracks

These are candidates for discovery and phased delivery, not current MVP requirements.

### 4.1 Photo-assisted move assessment

Explore a camera flow that starts with two customer-captured photos of the items or rooms being moved. A future AI-assisted assessment could:

1. Suggest a reviewable inventory of visible items.
2. Estimate a volume range and explain uncertainty.
3. Recommend a vehicle using the existing deterministic capacity rules.
4. Ask the customer to confirm or correct the inventory before it is saved.
5. Request additional photos or fall back to manual volume and weight entry when the images do not provide enough evidence.

The initial experience must not treat two photos as a complete view of a home. AI output must not automatically set a final price, confirm service availability or create a booking.

Before implementation, decide the photo guidance, supported image formats and limits, model/provider, confidence behavior, accessibility, consent, private storage, access controls and deletion period. The current app does not upload or analyze photos.

### 4.2 Existing application data

Consider importing historical records from an existing application after identifying its owner-approved source system and schema. A migration should begin with a read-only inventory and field mapping, then use a sanitized test extract, deduplication rules, validation counts, a rehearsed dry run and a rollback plan.

Do not assume the source database, data quality, consent basis or target mapping. Do not copy production personal data into local development or send it to an AI service without an explicit, reviewed purpose and safeguards.

### 4.3 Delivery and tracking

Explore delivery workflows after clarifying whether the need is:

- Status and scheduling for a household move;
- Small-parcel or last-mile delivery; or
- Both as separate products.

Potential requirements include assignment, pickup/delivery windows, status history, customer notifications and proof of delivery. These workflows are not currently implemented.

### 4.4 Relocation ecosystem

Other potential areas include accommodation discovery, storage, packing materials, resale or donation of unwanted items, and home services. Each should be validated as a separate user need before adding lead types, providers, payments or integrations.

## 5. Suggested sequencing

1. **Stabilize the moving-request MVP:** verify the customer journey, active service areas, operational data and security boundaries.
2. **Discover photo assessment:** define capture instructions, consent and retention; establish a manual estimate baseline; prototype an editable AI suggestion and measure it against human estimates.
3. **Discover historical-data migration:** identify the source and ownership, document mappings and quality issues, then rehearse import and reconciliation without a production cutover.
4. **Define delivery scope:** select moving-service tracking, parcel delivery or separate workflows before writing delivery APIs and lifecycle states.
5. **Expand the ecosystem incrementally:** prioritize only validated services and locations, with independent acceptance criteria and operational support.

This sequence is provisional. No provider, database migration target, delivery model or release date has been selected.

## 6. Architecture direction

Keep the current Spring Boot modular monolith and REST contracts as the system of record for customer requests. A future image-assessment capability should sit behind a narrow, replaceable integration boundary and return a versioned, reviewable suggestion; existing rules remain responsible for validated vehicle matching.

Image files, if introduced, should use private storage and short-lived access rather than public URLs. Keep image metadata, consent and retention decisions auditable. Historical-data import should be a controlled migration workflow, not an unrestricted public API. Delivery should have its own explicit lifecycle and permissions if approved.

These are design constraints for future planning, not infrastructure already provisioned.

## 7. Decisions to resolve before implementation

- What exactly should the two photos show, and when should the app request more?
- Which inventory fields and estimate ranges should AI return, and how will accuracy be measured?
- What consent, storage location, access and deletion rules apply to photos?
- Which existing application contains the historical data, who owns it, and which records may be migrated?
- Does delivery mean household-move tracking, parcel delivery or both?
- Which cities and services are actually verified and available?

Resolve these decisions in the relevant feature specification before creating implementation tasks.
