# Auto Track — Vehicle Cost & Maintenance Manager

CIS2232 Project

## Development Team

- Business Client: Prabin
- Lead Developer: Brian 
- Quality Control: Harry  

## Description

Auto Track is a vehicle management web application designed to help people evaluate used vehicles and understand the potential cost of purchasing and owning them. Buying a used vehicle can involve more than simply comparing the seller's asking price. Mileage, previous accident claims, estimated repair costs, vehicle market value, and inspection status can all affect the overall financial decision. Auto Track will provide a simple way for users to enter important vehicle information and calculate the estimated cost and potential savings of a vehicle.
The primary purpose of the application is to give users a centralized place to record information about used vehicles they are considering. Users can enter the vehicle's make, model, year, mileage, asking price, estimated market value, accident claim amount, estimated repair costs, ownership count, and inspection status.
The system will use this information to calculate the total estimated purchase cost and compare it with the estimated market value. This allows users to quickly see how much they may potentially save or spend compared with the estimated value of the vehicle. The application is intended to assist users with organizing information and making informed comparisons rather than replacing a professional vehicle inspection or appraisal.
The initial web application will focus on entering, viewing, updating, and comparing vehicle information. In the future, Auto Track could be expanded into a mobile application for vehicle owners. Additional features could include maintenance records, fuel expenses, insurance costs, tire tracking, service reminders, vehicle photos, and total ownership cost tracking. This would allow Auto Track to develop from a used-car evaluation tool into a complete vehicle management application.


## Color

Main Color: Deep Navy Blue

## Required Fields

| Field | Type | Description |
| --- | --- | --- |
| Vehicle Id | Int | A unique identifier automatically assigned to each vehicle record. |
| Make | String | The manufacturer of the vehicle. |
| Model | String | The specific vehicle model. |
| Year | Integer | The model year of the vehicle. |
| Mileage | Double | The current mileage in kilometers. |
| Asking Price | Double | The seller's asking price. |
| Market Value | Double | The estimated current market value. |
| Accident Claim Amount | Double | The total reported accident claim amount, if known. |
| Estimated Repairs | Double | The estimated cost of repairs required. |
| Ownership Count | Integer | The number of previous owners. |
| Inspection Status | Boolean | Indicates whether the vehicle has passed inspection. |
| Other Costs | Double | Any additional costs associated with the vehicle. |

## Calculation

Auto Track will calculate the Total Estimated Cost of a vehicle by combining the asking price, estimated repair costs, and other costs associated with purchasing the vehicle.

**Total Estimated Cost = Asking Price + Estimated Repairs + Other Costs**

For example, if a vehicle has:
- Asking Price: $12,500
- Estimated Repairs: $800
- Other Costs: $500

**Total Estimated Cost = $12,500 + $800 + $500 = $13,800**

The system will then compare the Total Estimated Cost with the vehicle's estimated market value to calculate the Potential Difference.

**Potential Difference = Market Value - Total Estimated Cost**

If the estimated market value is $15,000:

**Potential Difference = $15,000 - $13,800 = $1,200**

Estimated Repairs and Other Costs can be entered as $0 when there are no additional costs.

This calculation helps users understand the estimated overall purchase cost of a vehicle compared with its market value.



## Report Details

### Vehicle Search Report

**Use Case:** Allow users to search for vehicles by make or model and view their information and estimated costs.

**Input:** Users enter a vehicle make or model to search for matching vehicles.

**Output:** Vehicle information displayed in a table format.

**Description:** Users can enter a vehicle make or model to search for matching vehicles stored in the database. The report will display all matching vehicles along with their details and estimated costs.

**Report Data Includes:**

- Vehicle ID
- Make
- Model
- Year
- Mileage
- Asking Price
- Estimated Repairs
- Other Costs
- Total Estimated Cost
- Market Value
- Potential Difference

**File Output:** The report results are automatically saved to a timestamped text file in `C:\cis2232`.

---


### Vehicle Cost Comparison Report

**Use Case:** Allow users to compare the estimated total costs and market values of vehicles stored in the database.

**Input:** Users can enter a vehicle make or model to compare matching vehicles. Leaving the search field blank displays all vehicles.

**Output:** Vehicle cost information displayed in a comparison table and horizontal bar chart.

**Description:** Users can search for vehicles by make or model to compare their estimated total costs against their market values. The report displays a table and horizontal bar chart showing the financial differences between vehicles.

**Report Data Includes:**

- Vehicle Make and Model
- Vehicle Year
- Total Estimated Cost
- Market Value
- Potential Difference

**Chart Details:**

| Component | Description |
| --- | --- |
| Chart Type | Horizontal Bar Chart |
| Categories | Vehicle Make, Model, and Year |
| Values | Dollar Amount ($) |
| First Bar | Total Estimated Cost |
| Second Bar | Market Value |

**File Output:** The report results are automatically saved to a timestamped text file in `C:\cis2232`.

This report helps users identify which vehicles offer the best potential financial value by comparing their estimated expenses against their market values.

---

## Sprint 2 — JDBC and File I/O

Both Auto Track reports retrieve vehicle information from the MySQL database using JDBC through the `VehicleReportDAO` class.

The DAO uses `PreparedStatement` to execute SQL queries and `ResultSet` to retrieve matching vehicle records.

When a report is generated, the application displays the results on the webpage and automatically saves them to a timestamped text file in the `C:\cis2232` folder.

### Report Files

| Report | Filename Format |
| --- | --- |
| Vehicle Search Report | `VehicleSearchReport_yyyyMMdd_HHmmss_SSS.txt` |
| Vehicle Cost Comparison Report | `VehicleCostComparison_yyyyMMdd_HHmmss_SSS.txt` |

### Report URLs

The following URLs are available when the Spring Boot application is running locally.

| Report | URL |
| --- | --- |
| Vehicle Search Report | [Open Vehicle Search](http://localhost:8080/auto-track/reports/search) |
| Vehicle Cost Comparison Report | [Open Cost Comparison](http://localhost:8080/auto-track/reports/comparison) |

---

## Sprint 3 — MVC, CRUD, JPA and Validation

Auto Track provides vehicle record management using
Spring MVC, Spring Data JPA, Hibernate and Thymeleaf.

### Functionality

- View all vehicle records.
- Add new vehicle records.
- Update existing vehicle records.
- Delete vehicle records.
- View individual vehicle details.
- Calculate total estimated cost.
- Calculate potential difference.
- Validate vehicle information before saving.
- Display field-specific validation messages.

Spring Data JPA is used to perform database operations
through the VehicleRepository interface.

The application uses Thymeleaf templates to display
vehicle information, forms and business calculation results.

---

## Sprint 4 — Web Service API

Auto Track provides REST and GraphQL services for accessing
vehicle information and performing database operations.

### REST API

- Retrieve all vehicles.
- Retrieve an individual vehicle by ID.
- Create vehicle records.
- Update vehicle records.
- Delete vehicle records.
- Validate submitted vehicle information.
- Return appropriate HTTP response codes.

### HTTP Response Codes

| Code | Description |
| --- | --- |
| 200 | Successful retrieval or update |
| 201 | Vehicle created successfully |
| 204 | Vehicle deleted successfully |
| 400 | Invalid vehicle information |
| 401 | Missing or invalid authentication token |
| 403 | Access denied when authorization requirements are not met |
| 404 | Vehicle not found |

### Swagger

Swagger provides interactive REST API documentation
and endpoint testing.

### GraphQL

GraphQL supports retrieving all vehicles, retrieving
individual vehicles and creating new vehicle records.

### Java REST Client

A standalone Java client communicates with the Auto Track
REST API and retrieves vehicle information.

### Postman

Postman is used to test REST endpoints, response codes,
input validation and secured API requests.

### OAuth Security

A secured GET endpoint uses Spring Security,
OAuth 2.0 and JWT authentication.

Requests without a valid authentication token are rejected.

---

## Sprint 5 — Project Review and Testing

Sprint 5 focuses on final project improvements,
programming standards, additional business functionality
and comprehensive quality assurance testing.

### Search Functionality

The Vehicle List page supports searching by:

- Vehicle make.
- Vehicle model.
- Partial search terms.
- Case-insensitive search terms.

A custom Spring Data JPA repository method was added:

`findByMakeContainingIgnoreCaseOrModelContainingIgnoreCase`

The VehicleController uses this method to retrieve
matching vehicle records directly from the database.

### Additional Business Validation

A custom business rule prevents users from entering
a vehicle model year more than one year ahead of
the current calendar year.

The maximum permitted year is calculated dynamically.

This validation is implemented through VehicleValidationBO
and applied to MVC, REST and GraphQL operations.

### User Interface Improvements

- Improved Vehicle List formatting.
- Responsive Add and Edit Vehicle forms.
- Organized form sections.
- Required field indicators.
- Improved validation messages.
- Formatted currency and mileage values.
- Vehicle calculation summary cards.
- Positive and negative calculation indicators.
- Updated About page.
- Improved navigation.

### Programming Standards

The main business controllers and related classes
were reviewed for CIS programming standards.

Improvements include:

- File header comments.
- Class and method Javadocs.
- Constructor documentation.
- Parameter and return value documentation.
- Exception documentation.
- Descriptive naming conventions.
- Consistent indentation and formatting.
- Improved exception logging.
- Reduced duplicated code.
- Removal of unused application template files.

### Quality Assurance

The completed application was reviewed and tested
to verify functionality from previous sprints
and the additional Sprint 5 requirements.

The final application is located in:

`Project/auto_track_app`

---

## Assignment 4 — External API Integration

Auto Track integrates the National Highway Traffic
Safety Administration (NHTSA) Vehicle Recalls API
directly into the existing Spring MVC application.

### External Web Service

API Endpoint:

https://api.nhtsa.gov/recalls/recallsByVehicle

The web service retrieves vehicle safety recall
information using the following search parameters:

- Vehicle make.
- Vehicle model.
- Vehicle model year.

### Java Implementation

The external API integration uses:

| Component | Responsibility |
| --- | --- |
| VehicleRecallController | Validates input and handles MVC requests |
| VehicleRecallService | Constructs API requests and processes JSON |
| CisUtilityNetwork | Handles HTTP communication |
| VehicleRecall | Stores individual recall information |
| VehicleRecallResponse | Stores the complete processed response |
| recalls/search.html | Displays recall information |

### Displayed API Attributes

- Total recall count.
- API response message.
- Manufacturer.
- NHTSA campaign number.
- Do not drive warning.
- Park outside warning.
- Over-the-air update indicator.
- Report received date.
- Affected component.
- Recall summary.
- Safety consequence.
- Recommended remedy.
- Additional notes.
- Model year.
- Make.
- Model.

The application also provides input validation,
connection error handling, no-results messages
and conditional safety warnings.

The Vehicle Recalls feature is accessible directly
from the main application navigation menu.

Recall information is based on United States NHTSA data.
Results do not confirm whether an individual vehicle
is affected or whether recall repairs have been completed.

---

## Automated Unit Testing

The application contains automated unit tests
using JUnit and Mockito.

| Test Class | Tests Passed |
| --- | ---: |
| VehicleBOTest | 3 |
| VehicleServiceTest | 9 |
| SecureVehicleServiceTest | 3 |
| VehicleRecallServiceTest | 1 |
| **Total** | **16** |

Final Maven test results:

- Tests run: 16
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

## Final Regression Testing

| Testing Category | Verification Checks Passed |
| --- | ---: |
| Automated unit tests | 16/16 |
| MVC, search and validation | 20/20 |
| Reports, charts and file exports | 15/15 |
| REST API and Swagger | 17/17 |
| Java REST client | 6/6 |
| GraphQL | 10/10 |
| Postman and OAuth security | 6/6 |
| NHTSA Vehicle Recalls API | 10/10 |
| **Total** | **100/100** |

Additional verification was completed after transferring
the final application into the Project folder.

All 16 automated unit tests continued to pass.

---

## Technologies Used

- Java
- Spring Boot
- Spring MVC
- Spring Data JPA
- Hibernate
- MySQL
- JDBC
- Thymeleaf
- HTML and CSS
- REST
- JSON
- GraphQL
- Spring Security
- OAuth 2.0 and JWT
- Swagger
- Postman
- JUnit
- Mockito
- Maven
- Git and GitHub
- IntelliJ IDEA
- NHTSA Vehicle Recalls API

---

## Application URLs

The following URLs are available when the application
is running locally with its database configured.

| Page or Service | URL |
| --- | --- |
| Homepage | http://localhost:8080/auto-track/ |
| Vehicle List | http://localhost:8080/auto-track/vehicles |
| Add Vehicle | http://localhost:8080/auto-track/vehicles/add |
| Reports | http://localhost:8080/auto-track/report |
| Vehicle Search Report | http://localhost:8080/auto-track/reports/search |
| Vehicle Cost Comparison | http://localhost:8080/auto-track/reports/comparison |
| Vehicle Recalls | http://localhost:8080/auto-track/recalls |
| About | http://localhost:8080/auto-track/about |
| Swagger | http://localhost:8080/auto-track/swagger-ui/index.html |
| GraphiQL | http://localhost:8080/auto-track/graphiql |
| Secured REST API | http://localhost:8080/auto-track/apisecure/v1/vehicles |

---

## Project Status

Sprint 5 and Assignment 4 development are complete.

The application has been reviewed for functionality,
programming standards and quality assurance.

Final testing has been completed successfully.

Developed for CIS-2232.


