# APEX Placement Partners

> **Bridging the Gap Between Tier 2/3/4 India and Tier 1 Opportunity.**

A unified monorepo housing the **web platform** and **mobile applications** for **APEX Placement Partners** — a career-readiness and education reform ecosystem empowering students from Class 10, Class 12, ITI, Diploma, Bachelor's, and Master's programs with structured career guidance, training, and placement support.

**Live Site:** [apex-placement-partners.vercel.app](https://apex-placement-partners.vercel.app)

---

## Download for Android

**[Download apex-placement-partners.apk](https://github.com/krhrishabh14/APEX-PLACEMENT-PARTNERS/releases/latest/download/apex-placement-partners.apk)** (Android 7.0 or newer)

1. Open the link on your phone and download the file.
2. Tap the downloaded file. If Android asks, allow your browser to install apps.
3. Tap **Install**, then open **Apex Placement Partners**.

This is a debug build for testing. It is built from `app-v2/`. Each build is signed with a new key, so to update you must uninstall the old app first, which also deletes the data saved in it.

---

## Repository Structure

This monorepo consolidates the previously separate web and mobile repositories while preserving their full Git commit histories:

```text
APEX-PLACEMENT-PARTNERS/
├── web/           # Web application / landing page (formerly apexplacementpartners)
├── app-v2/        # Latest Kotlin full-stack mobile app (formerly APEX-PLACEMENT-PARTNERS-APP)
├── legacy-app/    # Initial Kotlin mobile app version (original APEX-PLACEMENT-PARTNERS)
└── README.md

```

| Directory | Stack | Origin | Description |
| --- | --- | --- | --- |
| **`web/`** | JavaScript | `apexplacementpartners` | Web platform & landing page |
| **`app-v2/`** | Kotlin | `APEX-PLACEMENT-PARTNERS-APP` | Full-stack mobile application (latest) |
| **`legacy-app/`** | Kotlin | `APEX-PLACEMENT-PARTNERS` | Earlier mobile app draft (archived in-repo) |

---

## Our 10 Pillars

APEX brings every stage of career preparation together under one platform:

1. **Soft Skill Training**
2. **Structured Roadmaps**
3. **Career Guidance**
4. **Courses & Curriculum**
5. **Software Training**
6. **Resume Building**
7. **Job Search Strategy**
8. **Networking**
9. **Study Resources**
10. **Notifications & Support**

## Who We Serve

* **Class 10 & Class 12 Students**
* **ITI & Diploma Students**
* **Bachelor's & Master's Students**

## Why Choose APEX?

* **Industry-Ready Skills** — Practical skills aligned with employer demand.
* **Personalized Roadmaps** — Clear, step-by-step career direction for every student.
* **Placement Support** — Job search strategy, networking, and interview preparation.
* **Mentor Network** — Direct access to experienced professionals and alumni.

## Business Model

* Student Subscriptions & Premium Mentorship
* Institution & Recruiter Partnerships
* Certification Programs
* CSR & Sponsorships

---

## Deployment

The site in `web/` is deployed to Vercel, and every push to `main` updates it. If you set up your own deployment, use `web` as the **Root Directory**.

## Author

**Hrishabh Kumar**

* **GitHub:** [@krhrishabh14](https://github.com/krhrishabh14)
* **LinkedIn:** [linkedin.com/in/hrishabh-kumar-01b941282](https://www.linkedin.com/in/hrishabh-kumar-01b941282)

## License

© 2026 Apex Placement Partners. All Rights Reserved.
