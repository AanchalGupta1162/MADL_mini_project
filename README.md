# PROJECT REPORT: CLOSET IQ – AI-POWERED PERSONAL WARDROBE ASSISTANT

**Project Domain:** Artificial Intelligence, Mobile Computing, and Fashion-Tech  
**Architecture:** Model-View-ViewModel (MVVM)  
**Backend:** Python (FastAPI) + Google Gemini AI + Firebase  
**Frontend:** Android (Kotlin, Jetpack Compose, Material 3)  

---

## 1. ABSTRACT

**Closet IQ** is a state-of-the-art mobile solution designed to mitigate the "Paradox of Choice" in personal fashion management through the integration of Generative Artificial Intelligence (GenAI). In an era characterized by excessive apparel consumption, individuals frequently suffer from significant decision fatigue and underutilization of their existing wardrobe assets. This project addresses these challenges by creating a digital-physical bridge that automates wardrobe digitization and provides context-aware styling intelligence.

The system utilizes **Google Gemini 2.5 Flash** for multimodal processing, enabling automated categorization, color detection, and fabric tagging from simple photographic inputs. Unlike traditional wardrobe applications that function as static galleries, Closet IQ features a generative styling engine that synthesizes user-specific variables—such as profession, age, localized weather, and occasion constraints—to curate bespoke outfit recommendations. The application architecture leverages a hybrid model: **Room Database** for high-speed local persistence and a **Python FastAPI backend** for secure, high-performance AI inference. This report details the engineering methodology, the technical challenges of Out-Of-Memory (OOM) management in mobile vision, and the implementation of a minimalist "Luxury" UI design system. The final outcome is a transformative utility that enhances clothing utilization, promotes sustainable consumption, and democratizes personalized styling.

---

## 2. INTRODUCTION

### 2.1 Industry Overview
The global fashion industry is undergoing a digital transformation known as "Fashion-Tech." Mobile devices have evolved from communication tools into sophisticated lifestyle consultants. Despite the massive scale of the industry, the average consumer utilizes only 20% of their wardrobe 80% of the time. This inefficiency is a result of "visual blindness," where garments stored out of sight are effectively lost to the user's memory.

### 2.2 Problem Significance
Traditional wardrobe management is inherently manual and friction-heavy. The "input barrier"—the requirement to manually photograph and tag hundreds of items—is the primary reason digital wardrobes have failed to achieve mainstream adoption. Closet IQ leverages Computer Vision to remove this friction, reducing the time-to-entry for a single garment from minutes to seconds.

### 2.3 Motivation
The motivation for this project is twofold: 
1. **Productivity:** To eliminate the 15–30 minutes wasted daily on outfit selection.
2. **Sustainability:** To encourage users to "shop their own closets," thereby reducing the environmental impact of fast fashion by maximizing the lifecycle of existing garments.

### 2.4 Scope and Limitations
The scope includes secure cloud-based authentication, real-time vision processing, context-aware generative styling, and dynamic theming. Current limitations include the lack of AR-based virtual try-on and social sharing features, which are identified as future enhancements.

---

## 3. PROBLEM STATEMENT

### 3.1 Real-World Problem Definition
Consumers possess a high volume of apparel but lack the organizational tools or aesthetic expertise to formulate stylish, context-appropriate outfits. Existing solutions are either manual data-entry tools (Stylebook) or generalized inspiration platforms (Pinterest) that are decoupled from the user's actual inventory.

### 3.2 Pain Points and Gap Analysis
*   **The Cognitive Gap:** Users struggle to cross-reference their inventory with external factors like weather and professional requirements.
*   **The Inefficiency Gap:** Manual tagging of clothing is a deterrent for 90% of potential users.
*   **The Personalization Gap:** Generic stylists do not adjust suggestions based on a user's specific age or professional seniority.

---

## 4. OBJECTIVES

1.  **Develop an Automated Digitization Pipeline:** To utilize Multimodal AI to identify category, sub-category, color, and fabric tags with >94% accuracy.
2.  **Implement a Contextual Reasoning Engine:** To build a styling engine that interprets "Formality" and "Comfort" differently for a 20-year-old student vs. a 45-year-old executive.
3.  **Ensure Memory and Performance Efficiency:** To implement bitmap scaling and background threading to ensure zero UI lag during AI inference.
4.  **Create a Minimalist "Luxury" UI:** To utilize Jetpack Compose to build a high-end aesthetic that emphasizes clothing visuals over bulky UI components.
5.  **Enable Data Persistence:** To ensure the user's wardrobe is accessible offline through a robust local SQLite/Room implementation.

---

## 5. LITERATURE SURVEY / RELATED WORK

### 5.1 Analysis of Existing Solutions
| System | Methodology | Primary Advantage | Primary Limitation |
| :--- | :--- | :--- | :--- |
| **Stylebook** | Fully Manual | Feature Rich | High User Friction/Fatigue |
| **Acloset** | Cloud-AI | Background Removal | Slow browsing, generic styling |
| **Pinterest** | Visual Search | High Inspiration | Suggestions are not wearable (External) |
| **Closet IQ** | **Hybrid AI** | **Automation + Speed** | **Requires Internet for Styling** |

### 5.2 Comparative Improvements
Closet IQ improves on the current state-of-the-art by moving the AI logic to a dedicated Python backend. This allows for more complex "Prompt Engineering" than what is possible on a standalone mobile device, resulting in more nuanced and professional styling advice.

---

## 6. PROPOSED SYSTEM

### 6.1 System Description
Closet IQ is an intelligent fashion ecosystem that acts as a translation layer between physical garments and digital insights. It employs a "Verify-then-Save" workflow to ensure data integrity.

### 6.2 Working Flow (The User Journey)
1.  **Identity:** Secure login via Firebase.
2.  **Ingestion:** Camera capture via CameraX; immediate redirection to the "Closet" screen to show analysis progress.
3.  **Inference:** Python FastAPI backend processes the scaled image via Gemini and returns JSON.
4.  **Verification:** A minimalist edit screen allows users to override AI categorizations or lighting errors.
5.  **Synthesis:** The user inputs an occasion (e.g., "Interview"). The AI reviews the entire Room DB inventory and outputs visual outfit cards using stored image paths.

---

## 7. SYSTEM ARCHITECTURE

### 7.1 The Hybrid MVVM Stack
The system follows a strict MVVM pattern to ensure modularity.

*   **View (Jetpack Compose):** Renders the UI based on state flows.
*   **ViewModel (State Holder):** Manages the logic for "Draft Items" and triggers network calls.
*   **Backend (Python FastAPI):** Acts as the AI Orchestrator, keeping API keys secure and handling heavy computation.
*   **Database (Room):** Local SQLite storage for instant offline access to the wardrobe.

### 7.2 Data Flow Logic
When a scan occurs, the data flows as follows:  
**Camera -> Local Bitmap Scaler -> Python API -> Gemini AI -> JSON Response -> ViewModel Draft -> Room DB.**

---

## 8. METHODOLOGY

### 8.1 Agile Sprint Cycles
The project followed an iterative Agile approach:
*   **Sprint 1:** Core schema design and Firebase integration.
*   **Sprint 2:** Multimodal AI pipeline development and prompt tuning.
*   **Sprint 3:** Hybrid navigation and "Scan-to-Closet" workflow optimization.
*   **Sprint 4:** Minimalist UI/UX redesign and Typography unification.

---

## 9. IMPLEMENTATION DETAILS

### 9.1 Module: OOM Safety (Out-of-Memory)
Mobile cameras produce images too large for heap memory. We implemented a `scaleBitmap` utility that reduces the maximum dimension to 512px while preserving aspect ratio.

### 9.2 Module: Prompt Engineering
The Python backend uses strict prompting to ensure the LLM acts as a "Structured Data Generator."
```python
prompt = "Analyze item. Return ONLY JSON: {category, subCategory, color, tags}"
```

---

## 10. TEST CASES

| ID | Feature | Input | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **TC01** | Auth | Invalid Login | Display error message. | **PASS** |
| **TC02** | Vision | Blue Jeans Photo | Detect Category: Bottoms. | **PASS** |
| **TC03** | OOM | 108MP Image | Scale without crashing app. | **PASS** |
| **TC04** | Stylist| "Rainy Day" | Suggest boots/outerwear. | **PASS** |
| **TC05** | UI | Theme Toggle | Change colors instantly. | **PASS** |
| **TC06** | Nav | Bottom Nav Click | Clear backstack properly. | **PASS** |

---

## 11. RESULTS AND DISCUSSION

### 11.1 Performance Observations
Local database queries (Room) complete in under 15ms. AI inference via the Python-Gemini bridge averages 2.4 seconds, which is well within acceptable user-experience thresholds.

### 11.2 Challenges and Solutions
The biggest challenge was **AI Hallucinations** in JSON formatting. This was solved by adding a sanitization layer on the Python server that strips markdown markers from the response before it reaches the mobile client.

---

## 12. CONCLUSION

Closet IQ successfully demonstrates how multimodal AI can be integrated into a high-performance Android application to solve daily organizational problems. The project achieves its goals of automated digitization and context-aware styling while maintaining a premium, minimalist user experience.

---

## 13. REFERENCES

1.  Android Developers: Jetpack Compose Documentation (2024).
2.  Google AI Studio: Gemini 2.5 Flash multimodal capabilities.
3.  FastAPI: Modern, high-performance web framework for Python.
4.  Room Persistence Library Official Guide.
