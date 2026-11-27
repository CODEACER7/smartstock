package com.smartstock.config;

import com.smartstock.entity.*;
import com.smartstock.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
@SuppressWarnings("null")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SaleRepository saleRepository;
    private final StockMovementRepository stockMovementRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, CategoryRepository categoryRepository, SupplierRepository supplierRepository, ProductRepository productRepository, PurchaseOrderRepository purchaseOrderRepository, SaleRepository saleRepository, StockMovementRepository stockMovementRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.saleRepository = saleRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            System.out.println(">>> SmartStock database already initialized; skipping demo seed data.");
            return;
        }

        System.out.println(">>> Initializing SmartStock Database Seed Data...");

        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .fullName("System Administrator")
                .email("admin@smartstock.com")
                .role(Role.ROLE_ADMIN)
                .active(true)
                .build();

        User manager = User.builder()
                .username("manager")
                .password(passwordEncoder.encode("manager123"))
                .fullName("Inventory Manager")
                .email("manager@smartstock.com")
                .role(Role.ROLE_MANAGER)
                .active(true)
                .build();

        User staff = User.builder()
                .username("staff")
                .password(passwordEncoder.encode("staff123"))
                .fullName("Sales Staff")
                .email("staff@smartstock.com")
                .role(Role.ROLE_STAFF)
                .active(true)
                .build();

        userRepository.saveAll(Arrays.asList(admin, manager, staff));

        Category catElectronics = Category.builder().name("Electronics & Devices").description("Laptops, monitors, peripherals, and smart devices").build();
        Category catOffice = Category.builder().name("Office Supplies").description("Paper, stationery, pens, and desk accessories").build();
        Category catFurniture = Category.builder().name("Ergonomic Furniture").description("Standing desks, ergonomic chairs, and filing units").build();
        Category catHardware = Category.builder().name("Tools & Hardware").description("Network cabling, hand tools, and mounting gear").build();
        Category catStorage = Category.builder().name("Storage & Packaging").description("Boxes, shelving units, tape, and protective bubble wrap").build();

        categoryRepository.saveAll(Arrays.asList(catElectronics, catOffice, catFurniture, catHardware, catStorage));

        Supplier supTech = Supplier.builder().name("TechComponents Inc").contactPerson("Johnathan Miller").email("sales@techcomponents.com").phone("+1-555-0192").address("100 Silicon Way, San Jose, CA").status(SupplierStatus.ACTIVE).build();
        Supplier supGlobal = Supplier.builder().name("Global Office Supply Co").contactPerson("Sarah Jenkins").email("orders@globaloffice.com").phone("+1-555-0144").address("450 Commerce Blvd, Chicago, IL").status(SupplierStatus.ACTIVE).build();
        Supplier supApex = Supplier.builder().name("Apex Furniture Ltd").contactPerson("Robert Vance").email("contact@apexfurniture.com").phone("+1-555-0188").address("78 Design Parkway, Grand Rapids, MI").status(SupplierStatus.ACTIVE).build();
        Supplier supIndustrial = Supplier.builder().name("Industrial Tools Corp").contactPerson("Elena Rostova").email("supply@industrialtools.com").phone("+1-555-0123").address("12 Steel Works Rd, Pittsburgh, PA").status(SupplierStatus.ACTIVE).build();
        Supplier supPackaging = Supplier.builder().name("Packaging Solutions Ltd").contactPerson("David Chen").email("info@packagingsolutions.com").phone("+1-555-0177").address("88 Logistics Way, Dallas, TX").status(SupplierStatus.ACTIVE).build();

        supplierRepository.saveAll(Arrays.asList(supTech, supGlobal, supApex, supIndustrial, supPackaging));

        List<Product> products = new ArrayList<>();

        products.add(Product.builder().sku("PROD-ELEC-001").name("Dell UltraSharp 27\" 4K Monitor").description("U2723QE IPS Display with USB-C Hub").price(new BigDecimal("599.99")).costPrice(new BigDecimal("420.00")).stockQuantity(45).minStockLevel(10).reorderLevel(15).category(catElectronics).supplier(supTech).active(true).build());
        products.add(Product.builder().sku("PROD-ELEC-002").name("Logitech MX Master 3S Mouse").description("Performance Wireless Mouse with Quiet Clicks").price(new BigDecimal("99.99")).costPrice(new BigDecimal("65.00")).stockQuantity(8).minStockLevel(5).reorderLevel(12).category(catElectronics).supplier(supTech).active(true).build());
        products.add(Product.builder().sku("PROD-ELEC-003").name("Keychron K2 Mechanical Keyboard").description("75% Wireless Mechanical Keyboard Gateron Brown").price(new BigDecimal("89.00")).costPrice(new BigDecimal("55.00")).stockQuantity(0).minStockLevel(5).reorderLevel(10).category(catElectronics).supplier(supTech).active(true).build());
        products.add(Product.builder().sku("PROD-ELEC-004").name("Anker 100W USB-C Charger").description("GaN III Fast Charging Block 4-Port").price(new BigDecimal("64.99")).costPrice(new BigDecimal("38.00")).stockQuantity(60).minStockLevel(15).reorderLevel(20).category(catElectronics).supplier(supTech).active(true).build());

        products.add(Product.builder().sku("PROD-OFF-001").name("Premium Multipurpose Copy Paper A4 (5 Reams)").description("92 Brightness 20lb White Copy Paper").price(new BigDecimal("39.99")).costPrice(new BigDecimal("22.50")).stockQuantity(120).minStockLevel(20).reorderLevel(30).category(catOffice).supplier(supGlobal).active(true).build());
        products.add(Product.builder().sku("PROD-OFF-002").name("Pilot G2 Gel Pens 0.7mm (Box of 12)").description("Smooth Black Gel Ink Pens").price(new BigDecimal("14.99")).costPrice(new BigDecimal("8.00")).stockQuantity(5).minStockLevel(10).reorderLevel(15).category(catOffice).supplier(supGlobal).active(true).build());
        products.add(Product.builder().sku("PROD-OFF-003").name("Heavy-Duty Desktop Stapler").description("Staples up to 50 sheets with anti-jam system").price(new BigDecimal("24.50")).costPrice(new BigDecimal("12.00")).stockQuantity(0).minStockLevel(5).reorderLevel(8).category(catOffice).supplier(supGlobal).active(true).build());

        products.add(Product.builder().sku("PROD-FURN-001").name("Herman Miller Sayl Ergonomic Chair").description("Suspension Back Office Task Chair").price(new BigDecimal("795.00")).costPrice(new BigDecimal("510.00")).stockQuantity(14).minStockLevel(4).reorderLevel(6).category(catFurniture).supplier(supApex).active(true).build());
        products.add(Product.builder().sku("PROD-FURN-002").name("Dual-Motor Electric Standing Desk 60x30").description("Height Adjustable Frame with Bamboo Top").price(new BigDecimal("499.00")).costPrice(new BigDecimal("310.00")).stockQuantity(3).minStockLevel(5).reorderLevel(8).category(catFurniture).supplier(supApex).active(true).build());
        products.add(Product.builder().sku("PROD-FURN-003").name("Under-Desk Mobile File Cabinet").description("3-Drawer Lockable Steel Storage").price(new BigDecimal("149.00")).costPrice(new BigDecimal("85.00")).stockQuantity(22).minStockLevel(5).reorderLevel(10).category(catFurniture).supplier(supApex).active(true).build());

        products.add(Product.builder().sku("PROD-HARD-001").name("Cat6 Ethernet Cable Roll 1000ft").description("Solid Copper UTP Network Cable").price(new BigDecimal("189.00")).costPrice(new BigDecimal("115.00")).stockQuantity(18).minStockLevel(5).reorderLevel(10).category(catHardware).supplier(supIndustrial).active(true).build());
        products.add(Product.builder().sku("PROD-HARD-002").name("Precision Electronics Toolkit 64-in-1").description("Driver kit for repair of computers and phones").price(new BigDecimal("34.99")).costPrice(new BigDecimal("18.00")).stockQuantity(4).minStockLevel(6).reorderLevel(10).category(catHardware).supplier(supIndustrial).active(true).build());
        products.add(Product.builder().sku("PROD-HARD-003").name("Wall-Mount Network Server Rack 12U").description("Heavy-Duty Steel Enclosure").price(new BigDecimal("229.00")).costPrice(new BigDecimal("140.00")).stockQuantity(9).minStockLevel(3).reorderLevel(5).category(catHardware).supplier(supIndustrial).active(true).build());

        products.add(Product.builder().sku("PROD-STOR-001").name("Heavy-Duty Moving Boxes (Pack of 25)").description("Corrugated Cardboard 18x18x16").price(new BigDecimal("45.00")).costPrice(new BigDecimal("24.00")).stockQuantity(85).minStockLevel(15).reorderLevel(25).category(catStorage).supplier(supPackaging).active(true).build());
        products.add(Product.builder().sku("PROD-STOR-002").name("Bubble Cushioning Wrap Roll 350ft").description("12 Inch Wide Perforated Air Bubble Wrap").price(new BigDecimal("32.50")).costPrice(new BigDecimal("16.00")).stockQuantity(35).minStockLevel(10).reorderLevel(15).category(catStorage).supplier(supPackaging).active(true).build());
        products.add(Product.builder().sku("PROD-STOR-003").name("Heavy-Duty Commercial Steel Shelving 5-Tier").description("72H x 48W x 24D Capacity 4000lbs").price(new BigDecimal("199.99")).costPrice(new BigDecimal("125.00")).stockQuantity(0).minStockLevel(4).reorderLevel(6).category(catStorage).supplier(supPackaging).active(true).build());

        List<Product> savedProducts = productRepository.saveAll(products);

        for (Product p : savedProducts) {
            if (p.getStockQuantity() > 0) {
                StockMovement initMovement = StockMovement.builder()
                        .product(p)
                        .type(MovementType.PURCHASE)
                        .quantity(p.getStockQuantity())
                        .previousStock(0)
                        .newStock(p.getStockQuantity())
                        .referenceNumber("INIT-STOCK-" + p.getSku())
                        .createdBy(admin)
                        .timestamp(LocalDateTime.now().minusDays(15))
                        .notes("Initial inventory load")
                        .build();
                stockMovementRepository.save(initMovement);
            }
        }

        Product pMonitor = savedProducts.get(0);
        PurchaseOrder po1 = PurchaseOrder.builder()
                .poNumber("PO-20261001-001")
                .supplier(supTech)
                .orderDate(LocalDateTime.now().minusDays(10))
                .expectedDeliveryDate(LocalDate.now().minusDays(3))
                .status(POStatus.RECEIVED)
                .createdBy(manager)
                .totalAmount(new BigDecimal("8400.00"))
                .build();
        po1.addItem(PurchaseOrderItem.builder().product(pMonitor).quantity(20).unitCost(new BigDecimal("420.00")).subtotal(new BigDecimal("8400.00")).build());
        purchaseOrderRepository.save(po1);

        Product pKeychron = savedProducts.get(2);
        PurchaseOrder po2 = PurchaseOrder.builder()
                .poNumber("PO-20261004-002")
                .supplier(supTech)
                .orderDate(LocalDateTime.now().minusDays(1))
                .expectedDeliveryDate(LocalDate.now().plusDays(5))
                .status(POStatus.ORDERED)
                .createdBy(manager)
                .totalAmount(new BigDecimal("1650.00"))
                .build();
        po2.addItem(PurchaseOrderItem.builder().product(pKeychron).quantity(30).unitCost(new BigDecimal("55.00")).subtotal(new BigDecimal("1650.00")).build());
        purchaseOrderRepository.save(po2);

        Product pMouse = savedProducts.get(1);
        Product pChair = savedProducts.get(7);

        Sale sale1 = Sale.builder()
                .invoiceNumber("INV-20261002-001")
                .saleDate(LocalDateTime.now().minusDays(3))
                .customerName("Acme Corp")
                .customerContact("billing@acme.com")
                .user(staff)
                .totalAmount(new BigDecimal("1590.00"))
                .build();
        sale1.addItem(SaleItem.builder().product(pMonitor).quantity(2).unitPrice(pMonitor.getPrice()).subtotal(pMonitor.getPrice().multiply(BigDecimal.valueOf(2))).build());
        sale1.addItem(SaleItem.builder().product(pMouse).quantity(4).unitPrice(pMouse.getPrice()).subtotal(pMouse.getPrice().multiply(BigDecimal.valueOf(4))).build());
        saleRepository.save(sale1);

        stockMovementRepository.save(StockMovement.builder().product(pMonitor).type(MovementType.SALE).quantity(2).previousStock(47).newStock(45).referenceNumber("INV-20261002-001").createdBy(staff).timestamp(LocalDateTime.now().minusDays(3)).notes("Sale to Acme Corp").build());
        stockMovementRepository.save(StockMovement.builder().product(pMouse).type(MovementType.SALE).quantity(4).previousStock(12).newStock(8).referenceNumber("INV-20261002-001").createdBy(staff).timestamp(LocalDateTime.now().minusDays(3)).notes("Sale to Acme Corp").build());

        Sale sale2 = Sale.builder()
                .invoiceNumber("INV-20261004-002")
                .saleDate(LocalDateTime.now().minusDays(1))
                .customerName("Nexus Solutions")
                .customerContact("+1-555-9088")
                .user(staff)
                .totalAmount(new BigDecimal("1590.00"))
                .build();
        sale2.addItem(SaleItem.builder().product(pChair).quantity(2).unitPrice(pChair.getPrice()).subtotal(pChair.getPrice().multiply(BigDecimal.valueOf(2))).build());
        saleRepository.save(sale2);

        stockMovementRepository.save(StockMovement.builder().product(pChair).type(MovementType.SALE).quantity(2).previousStock(16).newStock(14).referenceNumber("INV-20261004-002").createdBy(staff).timestamp(LocalDateTime.now().minusDays(1)).notes("Sale to Nexus Solutions").build());

        System.out.println(">>> SmartStock Database Seed Data Successfully Loaded!");
    }
}
