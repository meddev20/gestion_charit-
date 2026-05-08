# Project Context: Charity App

## Overview
This is a Spring Boot 3.x project designed for a charity application. It uses a multi-database approach with both Relational (PostgreSQL/H2) and NoSQL (MongoDB) data stores.

## Technical Stack
- **Framework**: Spring Boot 3.2.5
- **Build Tool**: Maven
- **Security**: Spring Security
- **View Engine**: Thymeleaf
- **Databases**:
  - PostgreSQL (Production)
  - H2 (Development/In-Memory)
  - MongoDB
- **Utilities**: Lombok, Spring Boot DevTools

## Project Structure
The project follows a standard layered architecture:
- `controller`: REST and Web controllers.
- `service`: Business logic layer.
- `repository`: Data access layer (JPA and MongoDB).
- `model`: Entity and Data models.
- `dto`: Data Transfer Objects.
- `config`: Configuration classes (Security, Database, etc.).

## Environment Profiles
- `dev`: Uses H2 database for rapid development.
- `prod`: Configured for PostgreSQL production environment (used in Docker).

## Docker Setup
The project is containerized using Docker and Docker Compose:
- **Dockerfile**: Multi-stage build using `maven:3.9` and `eclipse-temurin:21`.
- **Services**:
  - `app`: The Spring Boot application (exposed on port 8080).
  - `postgres`: PostgreSQL 15 database.
  - `mongodb`: MongoDB 6.0 database.
- **Orchestration**: `docker-compose.yml` manages service dependencies and environment variables.
- **Credentials**: Managed via `.env` file.

## Domain Model (JPA)
The following JPA entities are implemented with PostgreSQL in mind:
- **User**: System users with roles (`USER`, `ADMIN`, `SUPER_ADMIN`) and providers (`LOCAL`, `GOOGLE`).
- **Organisation**: Charities or organizations managing actions. Includes approval status and contact info.
- **CharityAction**: Specific events or campaigns with funding goals, categories (`EDUCATION`, `HEALTH`, etc.), and status (`ACTIVE`, `ARCHIVED`).
- **Donation**: Records of financial contributions, linking a `User` to a `CharityAction`.

### Relationships:
- `Organisation` 1:N `CharityAction`
- `User` 1:N `Donation`
- `CharityAction` 1:N `Donation`

## Audit & Media (MongoDB)
The following MongoDB documents are used for non-relational data:
- **MediaDocument**: Stores metadata for images and videos associated with `CharityAction` (stored in `media` collection).
- **ActionLog**: Audit logs for events related to `CharityAction` (stored in `action_logs` collection).

### Repositories:
- `MediaDocumentRepository`: Standard Mongo CRUD operations.
- `ActionLogRepository`: Standard Mongo CRUD operations.

## Repository Layer (Data Access)
The following JPA repositories provide data access with custom query methods:
- **UserRepository**: Includes `findByEmail` for authentication.
- **OrganisationRepository**: Includes `findByIsApproved` for moderation.
- **CharityActionRepository**: Includes `findByCategoryAndStatus` and `findByOrganisationId`.
- **DonationRepository**: Includes `findByUserIdOrderByCreatedAtDesc` for user donation history.

## Security Configuration
Spring Security is configured to support dual authentication:
- **Local Login**: Uses `CustomUserDetailsService` with `BCryptPasswordEncoder`. Users log in via email.
- **Google OAuth2**: Integrated via `oauth2Login`. On success, users are automatically registered/updated in the database with `GOOGLE` provider.
- **Authorization**:
    - `/admin/**`: Restricted to `ADMIN` or `SUPER_ADMIN`.
    - `/org/**`: Restricted to `ADMIN`.
    - `/`, `/login`, `/register`, `/actions`: Publicly accessible.
    - All other paths require authentication.

## User Registration
- **Process**: Users can register via `/register`.
- **Validation**:
    - Email uniqueness check.
    - Password hashing via `BCrypt`.
    - DTO-level validation (Email format, Name presence, Password length >= 8).
- **Default Role**: All new registrations are assigned the `USER` role and `LOCAL` provider.

## User Profile & History
- **Profile Management**: Accessible via `/profile`. Allows users to update their personal details and change their password.
- **Donation History**: Users can view a chronological list of their donations, including the charity action title, amount, date, and payment status.
- **Data Access**: Profile updates are handled by `UserService`, while history is retrieved via `DonationRepository`.

## Organisation Management
- **Registration**: Users can register an organization via `/org/register`.
- **Ownership**: Each organization is linked to a `User` owner via a 1:1 relationship.
- **Roles**: Upon registration, the owner's role is updated to `ADMIN` if they were previously a `USER`.
- **Approval Flow**: New organizations are marked as `isApproved=false`. They must be approved by an administrator before they can fully operate.
- **Profile**: Accessible via `/org/profile`, displaying status banners based on approval.

## Charity Action Management (Organisation)
- **CRUD Operations**: Organisations can manage their actions via `/org/actions`.
- **Pre-requisites**: Only approved organisations (`isApproved=true`) can create or edit actions.
- **Workflow**: 
    - **Create**: Automatically associated with the organization owner.
    - **Edit**: Allows updating campaign details.
    - **Archive**: Status-based soft deletion (sets status to `ARCHIVED`).
- **Validation**: Enforced via `CharityActionDto` (Future dates, positive funding goals, etc.).

## Media Management
- **Upload Support**: Organisations can upload images (JPEG, PNG) and videos (MP4) to charity actions.
- **Storage**:
    - **Local Filesystem**: Files are stored in a configurable `upload.dir` and served via `/uploads/**`.
    - **NoSQL (MongoDB)**: `MediaDocument` stores the file metadata, mapping filenames to action IDs and media types.
- **Validation**: Strict enforcement of 10MB file size limit and allowed MIME types in `MediaService`.
- **Public Display**: Media assets are dynamically rendered in the action detail gallery.

## Public Exploration
- **Search & Filtering**:
    - **Keyword Search**: Performs a case-insensitive `LIKE` search on action titles and descriptions.
    - **Categorical Filtering**: Filter actions by their assigned category.
    - **Status Restriction**: Only actions with `status=ACTIVE` are visible to the public.
- **Pagination**: Implemented using Spring Data `Pageable` to ensure scalability and performance.
- **Dynamic UI**: Features a sidebar for filtering and custom pagination controls.

## Super Admin Dashboard
- **Access Control**: Routes under `/admin/**` are strictly reserved for users with the `SUPER_ADMIN` role.
- **Organisation Moderation**:
    - Administrators can view all registered organizations via `/admin/organisations`.
    - **Approval**: Triggers an email notification to the organization owner using Spring Mail.
    - **Rejection**: Deletes the organization record from the database.
- **Notification System**: Integrated with `JavaMailSender` for real-time automated alerts.

## Donation Integration (Stripe)
- **Stripe Checkout**: Integrated via the Stripe Java SDK for secure, test-mode payment processing.
- **Payment Flow**:
    - Users select an amount on the `/actions/{id}/donate` page.
    - A Stripe Checkout Session is created with metadata linking to the action and user.
    - Upon successful payment, Stripe redirects to `/donate/success`, where the donation record is saved and the action's `amountRaised` is incremented.
- **Security**: Payment status is set to `COMPLETED` only after verifying the session with Stripe in the success callback.

## Progress & Donor Visibility
- **Dynamic Progress Tracking**: 
    - Real-time calculation of `amountRaised / fundingGoal`.
    - Automatic UI transitions: The "Donate" button is replaced by a "Goal Reached" badge when funding targets are met.
- **Transparency & Recognition**:
    - **Recent Donors**: Displays the top 5 most recent contributions for each action.
    - **Privacy Protection**: Anonymizes donor last names (e.g., "John D.") to ensure privacy while maintaining community recognition.

## HTML Notification System
- **Engine**: Powered by **Spring Mail** and **Thymeleaf HTML templates** for rich, professional emails.
- **Triggers**:
    - **Registration**: Automatically sends a "Welcome" email to new users.
    - **Organisation Approval**: Notifies owners immediately when their organization is approved.
    - **Donation Confirmation**: Sends detailed transaction summaries to donors after successful payments.
- **Service**: Centralized `NotificationService` handles template processing and secure MimeMessage delivery.

## Internationalization (i18n)
- **Languages**: Full support for **French** (default) and **Arabic**.
- **User Interface**:
    - **Language Switcher**: Seamless FR/AR toggle in the main navigation.
    - **RTL Support**: Automatic layout flipping for Arabic, including specific CSS for right-to-left orientation.
- **Configuration**: Implemented via `LocaleChangeInterceptor` and `CookieLocaleResolver`, persisting user language preferences across sessions.
- **Fragments**: Standardized UI through a shared layout fragment, ensuring consistent branding and language switching logic.

## Branding & Layout
- **Design System**: Built on **Bootstrap 5** with a focus on modern typography (**Plus Jakarta Sans**) and interactive elements.
- **Shared Layout**:
    - **Header**: Persistent navigation with a dynamic logo, role-based links, language switcher, and real-time notification indicators.
    - **Footer**: Professional footer containing organization mission statements and social connectivity.
- **Landing Page**:
    - **Hero Experience**: High-impact messaging with clear Call-to-Actions (CTAs) for registration and exploration.
    - **Impact Visualization**: Real-time stats display (Total Raised, Active Charities) to build trust and social proof.
    - **Featured Causes**: Automated showcase of the 3 most recent active charity actions to drive immediate engagement.
