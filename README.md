# YOURS2OURS

**Description**
Yours2Ours is a community-based platform designed to connect individuals who want to share, exchange, lend, donate, or access available skills, spaces, amenities, supplies, and other useful resources. The platform encourages community members to help one another by making unused resources more accessible and allowing people to offer their abilities and resources to those who need them.

Through Yours2Ours, users can create profiles, post available resources, request items or services, exchange skills, and connect with other community members. The project aims to promote cooperation, reduce unnecessary expenses, maximize resource utilization, and build stronger relationships within communities.

**Problem being adressed**
Many people in a community possess useful skills, spaces, tools, supplies, and amenities that remain underutilized because others are unaware of their availability. At the same time, individuals who need these resources often struggle to find someone who can provide them. This results in unnecessary expenses, wasted resources, limited access to useful services, and fewer opportunities for community interaction.

Furthermore, the absence of a centralized platform makes it difficult for individuals to offer, request, exchange, and share resources with their neighbors. Yours2Ours aims to address these problems by providing an organized and accessible platform that connects people who have something to offer with those who need it.

**Problem Objectives**
The general objective of Yours2Ours is to develop a community-based platform that connects individuals and encourages the sharing and exchange of skills, spaces, amenities, supplies, and other available resources. It aims to maximize resource utilization, reduce unnecessary expenses, promote cooperation, and strengthen relationships among community members.

**Users**
1. Community Members – People who offer, borrow, lend, or exchange skills and resources.
2. Resource Providers – Users who share their available skills, spaces, amenities, or supplies.
3. Resource Seekers – Users who need or request resources from other members.
4. System Administrator – Manages user accounts, monitors activities, and maintains the platform.

**Features**
1. User Registration and Profiles – Create accounts and manage personal information.
2. Skill Exchange – Offer or exchange skills such as tutoring, cooking, gardening, and repairs.
3. Space Sharing – Share available rooms, parking spaces, yards, and other areas.
4. Amenity Sharing – Allow community members to share facilities, equipment, and appliances.
5. Supply Sharing – Lend, donate, borrow, or exchange useful items.
6. Request System – Post requests for needed skills, spaces, or resources.
7. User Matching – Connect users based on their offers and requests.
8. Booking and Scheduling – Arrange dates and times for sharing or exchanges.
9. Ratings and Feedback – Rate and review completed transactions.

## Technologies Used

This project is developed using the following web technologies:

- **HTML (HyperText Markup Language)** – Used to structure the website's content, pages, forms, navigation menus, and resource listings.

- **CSS (Cascading Style Sheets)** – Used to design and style the website, including colors, fonts, layouts, and responsive elements to provide a clean and user-friendly interface.

- **JavaScript** – Used to add interactivity and functionality to the website, allowing users to interact with features such as resource listings, search functions, request forms, and other system activities.
- **Java** - Used for the back-end logic of the system, built with the Java standard library and no external frameworks. It uses object-oriented programming: a Resource base class with Skill, Space, Amenity, and Supply subclasses. This demonstrates encapsulation, inheritance, polymorphism, and abstraction. The Java code handles user accounts, resource listings, requests, matching, bookings, and reviews.

## Project Description

Yours2Ours is a community-based platform designed to connect individuals who want to share, exchange, or access available skills, spaces, amenities, supplies, and other resources. It aims to encourage cooperation, reduce unnecessary expenses, maximize resource utilization, and strengthen relationships among community members.

## Main Goal

To provide an accessible and user-friendly platform that makes community resource sharing and skill exchange easier, more organized, and more convenient.

## Developers

NeighborConnect Development Team

**Members**

Damayan, Zyrus Lindlie M. - FrontEnd Developer

Sastado, Vrenda Yziella - BackEnd Developer

Furto, Benhar F. - Documentation


# Yours2Ours

## OOP Concepts Used in the Yours2Ours Project

Yours2Ours applies the concepts learned in OOP 101 by organizing the system into classes and objects, using inheritance to group related resources, encapsulating data, and applying polymorphism to handle different types of shared resources. These concepts help make the program organized, reusable, and easier to maintain.

| OOP Concept | How It Is Used in the Project |
|---|---|
| **Encapsulation** | The project uses private fields in classes such as `User`, `Booking`, `Review`, and `Resource` to protect data. Getters and setters or specific methods are used to access and modify information, such as updating a user's profile or changing a booking status. |
| **Inheritance** | The `Skill`, `Space`, `Amenity`, and `Supply` classes inherit from the abstract `Resource` class. This allows them to share common attributes such as ID, owner, title, description, and sharing mode without repeating the same code. |
| **Polymorphism** | The project uses polymorphism through the `Resource` class and its subclasses. Each resource type overrides methods such as `getType()` and `detailLabel()` to provide its own specific information, such as skill level, equipment and condition, or quantity. |
| **Abstraction** | The abstract `Resource` class provides a common structure for all shared resources while hiding the specific implementation details of each resource type. It defines methods that subclasses must implement, such as `getType()` and `detailLabel()`. |
| **Classes and Objects** | The project uses classes such as `User`, `Resource`, `Booking`, `Request`, and `Review` to represent the different components of the sharing platform. Objects are created from these classes to store and manage actual user accounts, shared resources, booking transactions, requests, and reviews. |
| **Constructors** | Constructors are used to initialize objects with their necessary data. For example, the `User` constructor initializes a user's ID, name, email, location, and bio, while the `Booking` constructor initializes the details of a booking. |
| **Association** | The project connects different objects through their IDs. For example, a `Booking` is associated with a `User` and a `Resource`, while a `Review` is associated with a completed `Booking` and the users involved in the transaction. |

---

## Project Overview

Yours2Ours is a community-sharing platform designed to encourage members to share resources, skills, spaces, amenities, and supplies. By applying Object-Oriented Programming principles, the system organizes its components into reusable and manageable classes, making the application easier to maintain and develop.


## Instructions for Running the Program

Follow these steps to run Yours2Ours locally:

1. Download or clone the project repository.
2. Extract the project folder if it is downloaded as a ZIP file.
3. Open the project folder using Visual Studio Code or another code editor.
4. Locate the `index.html` file.
5. Open `index.html` in your preferred web browser.
6. Alternatively, install the **Live Server** extension in Visual Studio Code, right-click `index.html`, and select **Open with Live Server**.
7. Explore the available pages and features of Yours2Ours.

## Project Limitations

The Yours2Ours project has the following limitations:

- The resource-matching feature relies on basic keyword matching rather than advanced recommendation algorithms.
- Resource availability, descriptions, and user information depend on the accuracy of the data provided by community members.
- The system does not guarantee the quality, safety, or reliability of shared resources and arrangements.
- No real-time notifications for booking updates or request matches.
- Limited resource-matching accuracy when users provide incomplete or unrelated descriptions.
- No integrated online payment or transaction processing system.
- Limited data storage capabilities, as the system currently uses in-memory storage and data may not persist after restarting the server.
- Limited security and data protection features, with no advanced authentication or encryption mechanisms.



## Future Improvements

The following improvements may be implemented in future versions of **Yours2Ours** to enhance its functionality, usability, security, and overall user experience:

- **Secure User Authentication and Account Verification** – Implement a secure login and registration system with account verification to ensure safer and more reliable user interactions.

- **Real-Time Messaging** – Add a messaging feature that allows community members to communicate directly when discussing resource requests, offers, and exchanges.

- **Location-Based Search** – Integrate location-based search functionality to help users discover available resources and services within their local community.

- **Enhanced Matching System** – Improve the matching system through advanced filtering and recommendation features to connect users with relevant resources more efficiently.

- **Booking Calendars and Availability Tracking** – Introduce booking calendars that allow users to schedule resource sharing and monitor the availability of shared items, spaces, and services.

- **Notification System** – Implement notifications to inform users about new requests, bookings, exchanges, and other important platform activities.

- **Improved Mobile Responsiveness and Accessibility** – Optimize the platform for different screen sizes and devices while ensuring accessibility for all users.

- **Enhanced Security and Privacy Features** – Introduce additional security measures and privacy controls to protect user information and promote safe community interactions.
