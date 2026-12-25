# 🌟 Charity Action Management Platform

A modern, full-stack web application designed to connect passionate donors with verified charitable organizations. Built with **Spring Boot**, **MongoDB**, and **Thymeleaf**, this platform provides a seamless and secure ecosystem for launching campaigns, managing donations, and tracking global impact.

---

## 🚀 Features at a Glance

*   **Multi-Role Architecture:** Dedicated dashboards and permissions for Users, Organizations, and Super Admins.
*   **Rich Media Campaigns:** Organizations can upload images (PNG/JPG) and videos (MP4) to bring their campaigns to life with an immersive Lightbox viewing experience.
*   **Secure Donations:** Integrated payment flow (via Stripe) to safely process donor contributions.
*   **Real-time Analytics:** Track total amounts raised, number of donors, and active campaigns across the platform.
*   **Modern UI/UX:** Responsive, premium design built with Bootstrap 5, featuring micro-animations, glassmorphism, and dynamic content rendering.

---

## 🛠️ Technology Stack

*   **Backend:** Java 17, Spring Boot 3.2.5, Spring Security
*   **Database:** MongoDB
*   **Frontend:** Thymeleaf, HTML5, CSS3, Bootstrap 5, Vanilla JavaScript
*   **Build Tool:** Maven


---

## ⚙️ DevOps

[![CI/CD](https://github.com/meddev20/gestion_charit-/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/meddev20/gestion_charit-/actions/workflows/ci-cd.yml)

GitHub Actions pipeline, Terraform and Ansible infrastructure on Azure, Kubernetes (K3s), Prometheus, Grafana and Loki.

*   [Guide d'installation](docs/INSTALLATION.md)
*   [Architecture](docs/ARCHITECTURE.md)
*   [Rapport final](docs/RAPPORT.md)
*   [Guide de démonstration](docs/DEMONSTRATION.md)

**Branches:** work on `develop` (deployed to dev), then open a pull request to `main` (deployed to recette, then to production after approval).

---

## 💻 Getting Started

### Prerequisites
*   Java Development Kit (JDK) 17+
*   MongoDB installed and running locally (default port `27017`)
*   Maven

### Installation

1.  **Clone the repository:**
    ```bash
    git clone https://github.com/meddev20/gestion_charit-.git
    cd gestion_charit-
    ```

2.  **Configure Application:**
    Ensure MongoDB is running. The application is configured to connect to `mongodb://localhost:27017/charity_db` by default.

    To enable donations, set your Stripe test keys as environment variables before starting the app (never commit them):
    ```bash
    export STRIPE_API_KEY=your_secret_test_key
    export STRIPE_PUBLIC_KEY=your_publishable_test_key
    ```
    On Windows PowerShell, use `$env:STRIPE_API_KEY="your_secret_test_key"` instead.

3.  **Build and Run:**
    ```bash
    .\mvnw.cmd clean install
    .\mvnw.cmd spring-boot:run
    ```

4.  **Access the Application:**
    Open your browser and navigate to `http://localhost:8080`.

---

## 🎭 User Roles & Guide

The platform operates using three distinct roles. Upon initialization, the system creates sample accounts in the dev and recette environments only, never in production.

### 1. 🧑‍🤝‍🧑 Normal User (Donor)
The backbone of the platform, the donor explores causes and makes contributions.

*   **Registration:** Anyone can sign up via the public registration page.
*   **Capabilities:**
    *   Browse public organizations and active charity campaigns.
    *   View detailed campaign pages, including high-res image and video media.
    *   Make secure donations to specific campaigns.
    *   Access a personal dashboard to view total donated amounts and a history of all supported causes.

### 2. 🏢 Organisation (Admin)
Registered charities and NGOs that launch and manage funding campaigns.

*   **Registration:** A normal user can apply to register an organization. Once approved (or bypassed in dev), their role upgrades to `ROLE_ADMIN`.
*   **Test Account:** `org@charity.com` / `org123`
*   **Capabilities:**
    *   Access the **Organization Dashboard** to view total funds raised, active donors, and overall campaign performance.
    *   Launch new **Charity Actions** (Campaigns).
    *   **Media Uploads:** Attach mandatory visuals (Images or MP4 Videos) directly from their device to make campaigns engaging.
    *   Edit or Archive existing campaigns.
    *   Update the organization's public profile (Logo, description, contact info).

### 3. 👑 Super Admin
The platform overseer responsible for governance and global statistics.

*   **Local development account:** `admin@charity.com` / `admin123` (random password on the servers)
*   **Capabilities:**
    *   Access the **Super Admin Dashboard** for a bird's-eye view of the entire platform's financial health (Total Platform Revenue, Active Users, Organization Count).
    *   Manage Users (View, Edit, Delete).
    *   Manage Organizations (Approve pending NGO registrations, suspend organizations).
    *   Review all platform actions and donations globally.

---

## 📁 Project Structure

*   `src/main/java/com/charity/app/model`: Core domain entities (CharityAction, User, Organisation, Donation, MediaDocument).
*   `src/main/java/com/charity/app/repository`: MongoDB Data Access Layer.
*   `src/main/java/com/charity/app/service`: Business logic, media file handling, and statistics calculation.
*   `src/main/java/com/charity/app/controller`: Spring MVC Controllers handling routing and form submissions.
*   `src/main/resources/templates`: Thymeleaf HTML views, separated by role (`/admin`, `/org`, `/user`, `/public`).
*   `/uploads`: Local directory where campaign media (images/videos) are securely stored.

---

## 🤝 Contributing

This project is a collaborative effort. When contributing:
1. Create a feature branch (`git checkout -b feature/AmazingFeature`).
2. Commit your changes (`git commit -m 'Add some AmazingFeature'`).
3. Push to the branch (`git push origin feature/AmazingFeature`).
4. Open a Pull Request.

---
*Developed with passion for making a difference.*
