# Pharmacy Delivery System

A complete Java-based pharmacy management and delivery system that enables customers to order medications and pharmacists to manage inventory, prescriptions, and orders efficiently.

## 📋 Features

### Customer Features
- **User Registration & Authentication**: Secure login with email and password
- **Medication Browsing**: View available medicines with descriptions and prices
- **Shopping Cart**: Add/remove medicines, view cart summary
- **Order Placement**: Place orders with real-time inventory verification
- **Prescription Validation**: Orders requiring prescriptions are validated
- **Payment Processing**: Secure card payment integration
- **Order Tracking**: View order history and status
- **Session Management**: Persistent customer sessions

### Pharmacist Features
- **Secure Login**: Role-based access control
- **Inventory Management**: Add, update, and monitor medicine stock levels
- **Prescription Verification**: Validate customer prescriptions before fulfillment
- **Order Management**: Review, process, and update order statuses
- **Medicine Catalog**: Manage medicines (add new, update details)
- **Stock Alerts**: Real-time inventory tracking
- **Sales Overview**: View completed orders and transactions

### System Features
- **Multi-Role Support**: Separate interfaces for customers and pharmacists
- **Real-Time Inventory**: Automatic stock updates on orders
- **Payment Processing**: Integrated card payment system
- **Database Persistence**: All data stored in Apache Derby database
- **User Authentication**: Secure login with validation
- **Order History**: Complete transaction tracking

## 🛠 Technology Stack

- **Language**: Java 17
- **Build Tool**: Maven
- **Database**: Apache Derby 10.17.1.0
- **UI Framework**: Java Swing
- **Architecture**: Object-Oriented Design with layered architecture

## 📦 Project Structure

```
src/main/java/com/mycompany/pharmacy/
├── Main.java                      # Application entry point
├── LoginUI.java                   # Login interface
├── CustomerUI.java                # Customer dashboard
├── PharmacistUI.java              # Pharmacist dashboard
├── Person.java                    # Base person class
├── Customer.java                  # Customer entity
├── Pharmacist.java                # Pharmacist entity
├── Medicine.java                  # Medicine/Drug entity
├── Order.java                     # Order entity
├── OrderItem.java                 # Individual order line item
├── Card.java                      # Payment card entity
├── Payment.java                   # Payment processing
├── Prescription.java              # Prescription entity
├── Inventory.java                 # Inventory entity
├── Pharmacy.java                  # Pharmacy entity
├── DatabaseManager.java           # Database operations & schema
├── OrderController.java           # Order business logic
├── InventoryController.java       # Inventory business logic
├── PrescriptionController.java    # Prescription validation
├── AuthResult.java                # Authentication result wrapper
├── CustomerSession.java           # Session management
├── OrderSummary.java              # Order summary display
└── PharmacistOrderSummary.java    # Pharmacist order view
```

## 🗄 Database Schema

The application uses Apache Derby with the following tables:

- **CUSTOMERS**: Customer accounts (id, name, email, password, address)
- **PHARMACISTS**: Pharmacist accounts (id, name, email, password, address)
- **MEDICINES**: Medicine catalog (id, name, description, quantity, price, requires_prescription)
- **PHARMACIES**: Pharmacy locations (id, name, location)
- **INVENTORY**: Stock levels (pharmacy_id, medicine_id, quantity)
- **ORDERS**: Order records (id, customer_id, pharmacy_id, status, total)
- **ORDER_ITEMS**: Line items per order (id, order_id, medicine_id, quantity, price)
- **PRESCRIPTIONS**: Customer prescriptions (id, customer_id, medicine_id, quantity, date)

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Windows/Linux/macOS

## 💻 Usage

### Customer Workflow
1. **Launch Application** → Click "Customer Login"
2. **Login/Register** → Enter credentials or register new account
3. **Browse Medicines** → View available medications and details
4. **Add to Cart** → Select medicines and quantities
5. **Review Order** → Check cart summary and total price
6. **Validate Prescription** → If required, provide valid prescription
7. **Payment** → Enter card details and complete purchase
8. **Confirmation** → Receive order confirmation and tracking info

### Pharmacist Workflow
1. **Launch Application** → Click "Pharmacist Login"
2. **Login** → Use pharmacist credentials
3. **Choose Operation**:
   - **Manage Inventory**: Add/update medicine stock
   - **Process Orders**: Review customer orders and update status
   - **Verify Prescriptions**: Validate prescriptions for orders
4. **Update Database** → All changes persist to Derby database

## 🔐 Security Features
- Password-based authentication for customers and pharmacists
- Role-based access control (separate interfaces)
- Prescription validation before order fulfillment
- Payment card validation
- Session management to track user activities

## 📝 Configuration

Edit `pom.xml` to modify:
- Java compiler version (currently 17)
- Derby database version
- Maven plugins

Database connection: `jdbc:derby:PharmacyDB;create=true`

## 🏗 Architecture

**Layered Architecture**:
- **Presentation Layer**: UI classes (LoginUI, CustomerUI, PharmacistUI)
- **Business Logic Layer**: Controllers (OrderController, InventoryController, PrescriptionController)
- **Data Access Layer**: DatabaseManager with CRUD operations
- **Entity Layer**: Domain models (Customer, Pharmacist, Medicine, Order, etc.)

**Design Patterns Used**:
- MVC (Model-View-Controller)
- Singleton (DatabaseManager)
- Session Management Pattern

## 🔄 Workflow Examples

### Complete Order Process
```
Customer Login → Browse Medicines → Add to Cart → Review Order 
→ Validate Prescription (if needed) → Process Payment 
→ Order Confirmation → Pharmacist Fulfillment → Delivery
```

### Inventory Management
```
Pharmacist Login → View Current Inventory → Update Stock Levels 
→ Monitor Low Stock Items → Receive Alerts
```

## 📈 Future Enhancements

- Payment gateway integration (Stripe, PayPal)
- Email notifications for order updates
- SMS delivery tracking
- Medicine recommendations based on history
- Pharmacist-customer messaging system
- Advanced search and filtering
- Order delivery scheduling
- Loyalty/rewards program
- Multi-pharmacy support with routing
- Admin dashboard for system management

## 🐛 Known Limitations

- Single pharmacy support (can be extended)
- Basic UI (can be enhanced with modern frameworks)
- No email notifications
- Limited payment options
- No real-time order tracking

## 📄 License

This project is open source and available under the MIT License.

## 👥 Contributing

Contributions are welcome! Please follow these steps:
1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📧 Contact

For questions or feedback, please open an issue on GitHub.

## 🙏 Acknowledgments

- Apache Derby database team
- Java Swing framework
- Maven build automation

---

**Version**: 1.0.0  
**Last Updated**: May 2026  
**Status**: Complete & Functional
