# 🐾 PetCare — Pet Care Routine & Reminder Manager

> Every routine. Every pet. Never forgotten.

PetCare is a native Android application developed as
part of the Android Development course at Saint Joseph
University of Beirut (USJ).

The application helps pet owners organize daily care
routines, manage vaccination records, monitor supplies,
and receive reminders through a single application.

---

## 1. Project Idea and Intended Users

### Project Idea

Pet owners often rely on memory, calendars, messages,
or handwritten notes to manage their pets' needs.

PetCare centralizes this information in one application,
allowing users to organize their pets' routines,
track completed activities, and manage upcoming needs.

### Intended Users

- Individual pet owners
- Families with pets
- Owners managing multiple pets
- People who need assistance organizing pet care routines

---

## 2. Team Members and Contributions

### Yasser Hajj Youssef

GitHub: [yasser-hajj-youssef](https://github.com/yasser-hajj-youssef)

Main contributions:

- Pet registration and input validation
- Pet list and profile management
- Pet editing and deletion
- Pet notes management
- Pet ViewModels, DAO and Repository
- Dog and cat breed API integration
- Breed information and local caching
- Navigation Compose
- Notification foundation and permissions
- Notification deep links
- Settings and theme management
- Database migration to version 2
- Professional application UI redesign
- Final feature integration and improvements

### Tony Yammine

GitHub: [FYP202702](https://github.com/FYP202702)

Main contributions:

- Care task management
- Daily, weekly and monthly care routines
- Task completion and history
- Next due date calculation
- Reminder time configuration
- Care task editing and deletion
- Vaccine management
- Supply tracking and refill functionality
- Supply run-out estimation
- Due Today dashboard
- WorkManager reminder scheduling
- Reminder rules and duplicate notification prevention

### Shared Responsibilities

- Application architecture
- Database design
- Feature integration
- Functional testing and debugging
- Git and GitHub collaboration
- Final project preparation

---

## 3. Main Features

### Pet Management

- Register and manage multiple pets.
- Select a species and breed.
- Search available dog and cat breeds.
- View detailed pet profiles.
- Edit or delete existing pets.
- Save personal notes for each pet.
- Display automatic species-based pet avatars.

### Breed Information

- Integration with TheDogAPI and TheCatAPI.
- Retrieve breed information from external APIs.
- Display available breed characteristics.
- Cache breed information locally using Room.
- Support offline access to previously downloaded breeds.
- Periodically refresh breed information.

### Care Tasks

- Create daily, weekly or monthly care tasks.
- Configure preferred reminder times.
- Edit and delete care tasks.
- Mark a task as completed.
- Automatically calculate the next due date.
- View care completion history.

### Vaccine Management

- Register vaccine records for each pet.
- Configure vaccination and next due dates.
- Display upcoming, due and overdue status.
- Edit and delete vaccine records.
- Complete due vaccine activities from the dashboard.

Vaccination dates are entered by the user based on
information provided by their veterinarian.

### Supply Management

- Track food and other pet supplies.
- Record available quantities.
- Configure average daily consumption.
- Estimate remaining quantities and run-out dates.
- Identify low-stock supplies.
- Refill, edit or delete supply records.

### Due Today Dashboard

- Display care activities requiring attention.
- Display due and overdue vaccine records.
- Display supply warnings.
- Centralize important activities across pets.

### Notifications and Reminders

- Periodic background reminder checks.
- Notifications for eligible due activities.
- Notification permission management.
- Enable or disable reminders from Settings.
- Open the relevant pet profile through a notification.
- Prevent unnecessary duplicate notifications.

### Appearance and Settings

- Professional Material 3 interface.
- Light and dark themes.
- System theme support.
- Persistent user preferences.

---

## 4. Technologies and Android Concepts Used

| Technology | Purpose |
|---|---|
| Kotlin | Main programming language |
| Jetpack Compose | Declarative user interface |
| Material 3 | Application design and UI components |
| Navigation Compose | Screen navigation |
| MVVM | Separation of UI, logic and data |
| Repository Pattern | Centralized data access |
| ViewModel | UI state and business operations |
| Kotlin Coroutines | Asynchronous operations |
| Flow and StateFlow | Reactive data and UI updates |
| Room | Local SQLite database |
| KSP | Room code generation |
| Room Migration | Database schema upgrades |
| Retrofit | REST API communication |
| OkHttp | HTTP requests and API key headers |
| Gson | JSON conversion |
| DataStore | Persistent user preferences |
| WorkManager | Background tasks and reminders |
| Notifications | User reminder messages |
| Runtime Permissions | Notification authorization |
| Deep Links | Direct navigation to pet profiles |
| Git and GitHub | Version control and collaboration |
| Gradle | Build and dependency management |

---

## 5. Application Architecture

PetCare follows the MVVM architecture combined with
the Repository pattern.

```text
              Jetpack Compose UI
                      |
                      v
                  ViewModel
                      |
                      v
                 Repository
               /      |      \
              v       v       v
            Room   Retrofit  DataStore
              |       |       |
            SQLite  REST API  Preferences
```

### Presentation Layer

Contains Compose screens, reusable UI components,
navigation and ViewModels.

The UI displays the current state and sends user
actions to the appropriate ViewModel.

### ViewModel Layer

Manages UI state, handles user actions and launches
coroutines for asynchronous operations.

### Repository Layer

Provides a centralized interface for accessing
local data, remote data and user preferences.

### Local Data Layer

Room stores application information in a local
SQLite database.

DAO interfaces provide database operations, while
Entities represent database tables.

### Remote Data Layer

Retrofit communicates with TheDogAPI and TheCatAPI
to retrieve breed information.

Downloaded breed information is stored locally
to reduce repeated network requests and support
offline access.

### Background Work

WorkManager schedules periodic breed refresh
operations and reminder checks.

ReminderWorker evaluates due activities and uses
NotificationHelper to display eligible notifications.

### Reactive Data Flow

Room exposes observable data through Flow.

ViewModels transform this data into UI state,
allowing Jetpack Compose to update automatically
when stored information changes.

---

## 6. Project Structure

```text
app/src/main/java/com/example/petcare/
|
|-- AppContainer.kt
|-- PetCareApplication.kt
|-- MainActivity.kt
|
|-- data/
|   |-- AppDatabase.kt
|   |-- Entities.kt
|   |-- Migrations.kt
|   |-- DAO interfaces
|   |-- Repositories
|   |-- remote/
|       |-- BreedApi.kt
|
|-- ui/
|   |-- components/
|   |-- navigation/
|   |-- pets/
|   |-- petdetail/
|   |-- settings/
|   |-- today/
|   |-- theme/
|
|-- work/
|   |-- RefreshBreedsWorker.kt
|   |-- ReminderWorker.kt
|   |-- ReminderRules.kt
|   |-- WorkScheduler.kt
|
|-- notify/
    |-- NotificationChannels.kt
    |-- NotificationHelper.kt
```

### Main Application Components

- AppContainer: Initializes and provides the database,
  repositories and other application dependencies.

- PetCareApplication: Initializes application-level
  services and background work.

- MainActivity: Hosts the Compose interface,
  application theme and navigation.

- data: Contains data storage, database access,
  repositories and remote API communication.

- ui: Contains screens, ViewModels, navigation
  and reusable interface components.

- work: Contains background operations and
  reminder scheduling.

- notify: Contains notification creation and
  configuration.

---

## 7. Database Structure

PetCare uses Room Database version 2.

| Entity | Purpose |
|---|---|
| PetEntity | Stores pet profiles and notes |
| CareTaskEntity | Stores care tasks and reminder information |
| CareLogEntity | Stores task completion history |
| VaccineEntity | Stores vaccination records |
| SupplyEntity | Stores supply records |
| BreedEntity | Stores cached breed information |
| WeightEntity | Schema reserved for future weight tracking |

WeightEntity is currently part of the database schema
but does not have an implemented weight-tracking UI.

The application includes a Room migration from
database version 1 to version 2.

---

## 8. External API Integration

PetCare integrates with two external APIs:

- TheDogAPI: https://thedogapi.com/
- TheCatAPI: https://thecatapi.com/

Retrofit and OkHttp retrieve breed information
from these services.

The retrieved information is converted into Room
entities and stored in the local database.

Breed information is periodically refreshed using
WorkManager with a seven-day periodic interval,
subject to network availability and Android
background scheduling.

The application reads cached breed information
from Room rather than requesting the API every
time a user opens a pet profile.

---

## 9. Setup and Run Instructions

### Requirements

- Android Studio compatible with the project's
  configured Android Gradle Plugin.
- Android SDK 37 for compilation.
- Android device or emulator running Android 8.0
  (API 26) or later.
- Compatible Gradle JDK.
- Internet connection for downloading dependencies
  and retrieving breed information.
- Dog API and Cat API keys for breed synchronization.

### Step 1 — Clone the Repository

```bash
git clone https://github.com/yasser-hajj-youssef/Petcare.git
cd Petcare
```

### Step 2 — Open the Project

1. Launch Android Studio.
2. Select Open.
3. Select the cloned Petcare directory.
4. Wait for Gradle synchronization to complete.

### Step 3 — Configure API Keys

Obtain API keys from TheDogAPI and TheCatAPI.

Open the local.properties file located at the root
of the project.

Add the following lines while preserving the existing
Android SDK configuration:

```properties
DOG_API_KEY=your_dog_api_key
CAT_API_KEY=your_cat_api_key
```

Replace the placeholder values with your own API keys.

The application reads these properties through its
Gradle configuration and provides them to Retrofit.

Do not commit local.properties or real API keys
to GitHub.

BuildConfig is not an encrypted secret store.
API keys embedded in an APK may be extracted.

### Step 4 — Select a Device

Choose one of the following:

- Android emulator
- Physical Android phone with USB debugging enabled

### Step 5 — Run the Application

Select the app run configuration in Android Studio
and click Run.

Allow notification permissions when requested if
you want to use the reminder functionality.

---

## 10. Generate an APK

On Windows:

```powershell
.\gradlew.bat assembleDebug
```

On Linux or macOS:

```bash
./gradlew assembleDebug
```

The generated debug APK is located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

The APK can be installed on a compatible Android
device for testing and demonstration.

---

## 11. End-to-End Feature Example

### Completing a Care Task

1. The user opens a pet profile.
2. The user creates a recurring care task.
3. The user selects Mark Done.
4. The Compose screen sends the action to
   PetDetailViewModel.
5. The ViewModel launches a coroutine.
6. CareRepository handles the completion operation.
7. CareDao updates the task and records its history.
8. Room stores the changes in the local database.
9. Flow emits the updated information.
10. The Compose interface automatically displays
    the updated task, history and next due date.

```text
User Action
    |
    v
Compose Screen
    |
    v
PetDetailViewModel
    |
    v
CareRepository
    |
    v
CareDao
    |
    v
Room Database
    |
    v
Flow / StateFlow
    |
    v
Updated Compose UI
```

This demonstrates multiple Android course concepts
working together in a complete feature.

---

## 12. Testing and Demonstration

Suggested demonstration scenario:

1. Register a dog named Bella.
2. Select Golden Retriever as its breed.
3. Open the pet profile.
4. Add personal notes.
5. Create a daily feeding task.
6. Mark the task as completed.
7. Verify the completion history and next due date.
8. Add a fictional vaccine record.
9. Verify its status on the Due Today dashboard.
10. Add food supplies and configure daily consumption.
11. Verify the estimated run-out date.
12. Enable notifications from Settings.
13. Switch between light and dark mode.
14. Restart the application and verify data persistence.
15. Disable internet access and verify access to
    locally stored data and previously cached breeds.

The application has been manually tested during
development using Android devices.

Further automated test coverage is planned.

---

## 13. Known Limitations

- Initial breed synchronization requires internet
  access and valid API credentials.

- External APIs may experience outages, request
  limits or authentication errors.

- WorkManager performs periodic background checks
  rather than exact-time alarm scheduling.

- Notifications may be delayed due to Android
  background execution and battery restrictions.

- Notifications depend on user permissions and
  reminder settings.

- User data is stored locally on the device.

- Cloud synchronization and shared family accounts
  are not currently implemented.

- Weight tracking is reserved in the database
  schema but is not exposed through the interface.

- Automated test coverage remains limited.

PetCare is an organizational application and does
not provide medical diagnoses, treatment advice
or veterinary recommendations.

---

## 14. Future Improvements

- Exact-time reminder scheduling.
- Cloud backup and data synchronization.
- Shared family pet management.
- Weight tracking and visualization.
- Exportable pet care and vaccination records.
- Additional automated unit and UI tests.
- Improved network error handling.
- Further accessibility improvements.

---

## 15. Git and GitHub Collaboration

The project was developed collaboratively using
Git and GitHub.

Our development workflow included:

1. Defining tasks through issues.
2. Creating feature branches.
3. Implementing features independently.
4. Creating meaningful commits.
5. Opening pull requests.
6. Reviewing and integrating changes.
7. Merging completed features into main.
8. Testing the integrated application.

Repository:

https://github.com/yasser-hajj-youssef/Petcare

[Commit History](https://github.com/yasser-hajj-youssef/Petcare/commits/main/)

[Pull Requests](https://github.com/yasser-hajj-youssef/Petcare/pulls?q=is%3Apr+is%3Aclosed)

---

## 16. Academic Project

- University: Saint Joseph University of Beirut
- Program: Computer Science
- Course: Android Development
- Academic Year: 2026–2027
- Project: PetCare
- Team Members: Yasser Hajj Youssef and Tony Yammine

**Project Status: Final Course Project**

Developed as an educational Android application
demonstrating modern Android development concepts,
software architecture and collaborative development.
