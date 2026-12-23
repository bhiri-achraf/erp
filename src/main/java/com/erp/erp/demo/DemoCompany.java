package com.erp.erp.demo;

import com.erp.erp.accounting.dto.AccountRequest;
import com.erp.erp.accounting.dto.AccountResponse;
import com.erp.erp.accounting.dto.JournalEntryLineRequest;
import com.erp.erp.accounting.dto.JournalEntryRequest;
import com.erp.erp.accounting.entity.AccountType;
import com.erp.erp.accounting.service.AccountService;
import com.erp.erp.accounting.service.JournalEntryService;
import com.erp.erp.common.money.LineAmounts;
import com.erp.erp.common.money.PaymentMethod;
import com.erp.erp.department.dto.DepartmentRequest;
import com.erp.erp.department.service.DepartmentService;
import com.erp.erp.employee.dto.EmployeeRequest;
import com.erp.erp.employee.dto.TerminateRequest;
import com.erp.erp.employee.service.EmployeeService;
import com.erp.erp.partner.dto.PartnerRequest;
import com.erp.erp.partner.service.PartnerService;
import com.erp.erp.product.dto.CreateProduct;
import com.erp.erp.product.dto.CreateProductCategory;
import com.erp.erp.product.entity.ProductType;
import com.erp.erp.product.service.ProductCategoryService;
import com.erp.erp.product.service.ProductService;
import com.erp.erp.purchase.dto.*;
import com.erp.erp.purchase.service.GoodsReceiptService;
import com.erp.erp.purchase.service.PurchaseOrderService;
import com.erp.erp.purchase.service.SupplierBillService;
import com.erp.erp.purchase.service.SupplierPaymentService;
import com.erp.erp.sales.dto.*;
import com.erp.erp.sales.service.*;
import com.erp.erp.stock.dto.StockAdjustmentRequest;
import com.erp.erp.stock.service.StockService;
import com.erp.erp.taxrate.service.TaxRateService;
import com.erp.erp.units.service.UnitService;
import com.erp.erp.user.dto.CreateUserDto;
import com.erp.erp.user.entity.UserRole;
import com.erp.erp.user.service.UserService;
import com.erp.erp.warehouse.dto.WarehouseRequest;
import com.erp.erp.warehouse.service.WarehouseService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static com.erp.erp.common.money.PaymentMethod.*;

// Nova Office, a company that sells computers and office furniture: four months of work.
// Everything goes through the real services, so the stock, the invoices and the accounts agree.
// All names, emails and phone numbers are invented.
@Component
@RequiredArgsConstructor
@ConditionalOnBooleanProperty("app.demo.enabled")
@Transactional(propagation = Propagation.MANDATORY)
public class DemoCompany {
    private final UserService userService;
    private final DepartmentService departmentService;
    private final EmployeeService employeeService;
    private final UnitService unitService;
    private final TaxRateService taxRateService;
    private final ProductCategoryService productCategoryService;
    private final ProductService productService;
    private final PartnerService partnerService;
    private final WarehouseService warehouseService;
    private final StockService stockService;
    private final PurchaseOrderService purchaseOrderService;
    private final GoodsReceiptService goodsReceiptService;
    private final SupplierBillService supplierBillService;
    private final SupplierPaymentService supplierPaymentService;
    private final SalesOrderService salesOrderService;
    private final DeliveryService deliveryService;
    private final CustomerInvoiceService customerInvoiceService;
    private final CustomerPaymentService customerPaymentService;
    private final CustomerReturnService customerReturnService;
    private final CreditNoteService creditNoteService;
    private final CustomerRefundService customerRefundService;
    private final AccountService accountService;
    private final JournalEntryService journalEntryService;
    private final EntityManager entityManager;
    private final JdbcTemplate jdbc;

    public void create() {
        new Story().tell();
    }

    private record Item(String sku, String quantity, String discount) {
    }

    private record Event(int daysAgo, Runnable action) {
    }

    private static Item item(String sku, int quantity) {
        return new Item(sku, String.valueOf(quantity), null);
    }

    private static Item item(String sku, int quantity, String discount) {
        return new Item(sku, String.valueOf(quantity), discount);
    }

    private static BigDecimal money(String value) {
        return value == null ? null : new BigDecimal(value);
    }

    // The state of one run: the ids by code, and the events still to play.
    private class Story {
        private final LocalDate today = LocalDate.now();
        private final Map<String, Long> users = new HashMap<>();
        private final Map<String, Long> units = new HashMap<>();
        private final Map<String, Long> taxes = new HashMap<>();
        private final Map<String, Long> products = new HashMap<>();
        private final Map<String, Long> partners = new HashMap<>();
        private final Map<String, Long> warehouses = new HashMap<>();
        private final Map<String, Long> accounts = new HashMap<>();
        // the services date these two "today": corrected at the end
        private final Map<Long, LocalDate> invoiceDates = new LinkedHashMap<>();
        private final Map<Long, LocalDate> creditNoteDates = new LinkedHashMap<>();
        private final List<Event> events = new ArrayList<>();

        void tell() {
            people();
            catalog();
            partners();
            accounting();
            purchases();
            sales();
            // oldest first, so the numbers (SO-…-00001, 00002) follow the dates
            events.stream().sorted(Comparator.comparingInt(Event::daysAgo).reversed())
                    .forEach(event -> event.action().run());
            moveToThePast();
        }

        private void on(int daysAgo, Runnable action) {
            events.add(new Event(daysAgo, action));
        }

        private LocalDate ago(int days) {
            return today.minusDays(days);
        }

        // ---------- people ----------

        private void people() {
            user("sales", "Leila Mansour", UserRole.SALES);
            user("buyer", "Karim Haddad", UserRole.PURCHASING);
            user("stock", "Sami Trabelsi", UserRole.WAREHOUSE);
            user("books", "Nadia Ferchichi", UserRole.ACCOUNTANT, UserRole.MANAGER);

            Long management = department("MGT", "Management", null);
            Long sales = department("SAL", "Sales", management);
            Long purchasing = department("PUR", "Purchasing", management);
            Long logistics = department("LOG", "Logistics", management);
            Long finance = department("FIN", "Finance", management);
            Long support = department("SUP", "Customer support", sales);

            Long boss = employee("E001", "Mourad", "Ben Salem", "General manager", management, null, 2900, "6500.000");
            Long headOfSales = employee("E002", "Leila", "Mansour", "Head of sales", sales, boss, 2100, "3800.000");
            employee("E003", "Yassine", "Gharbi", "Sales representative", sales, headOfSales, 900, "2100.000");
            employee("E004", "Ines", "Jaziri", "Sales representative", sales, headOfSales, 420, "1950.000");
            employee("E005", "Karim", "Haddad", "Buyer", purchasing, boss, 1500, "2900.000");
            Long headOfStock = employee("E006", "Sami", "Trabelsi", "Warehouse manager", logistics, boss, 1800, "2700.000");
            employee("E007", "Walid", "Khelifi", "Warehouse worker", logistics, headOfStock, 640, "1500.000");
            Long left = employee("E008", "Rim", "Bouazizi", "Warehouse worker", logistics, headOfStock, 1100, "1450.000");
            employee("E009", "Nadia", "Ferchichi", "Accountant", finance, boss, 1700, "3200.000");
            employee("E010", "Omar", "Sassi", "Support technician", support, headOfSales, 300, "1900.000");
            employeeService.terminate(left, new TerminateRequest(ago(75)));
        }

        private void user(String key, String name, UserRole... roles) {
            // a random password nobody knows: these accounts only sign the documents
            users.put(key, userService.create(new CreateUserDto(email(name), UUID.randomUUID().toString(), name,
                    Set.of(roles))).id());
        }

        private String email(String name) {
            return name.toLowerCase(Locale.ROOT).replace(' ', '.') + "@novaoffice.example";
        }

        private Long department(String code, String name, Long parentId) {
            return departmentService.create(new DepartmentRequest(code, name, parentId)).id();
        }

        private Long employee(String number, String firstName, String lastName, String job, Long departmentId,
                              Long managerId, int hiredDaysAgo, String salary) {
            return employeeService.create(new EmployeeRequest(number, firstName, lastName,
                    email(firstName + " " + lastName), null, job, departmentId, managerId, ago(hiredDaysAgo),
                    money(salary))).id();
        }

        // ---------- catalog and warehouses ----------

        private void catalog() {
            unitService.findAll().forEach(unit -> units.put(unit.code(), unit.id()));
            taxRateService.findAll().forEach(tax -> taxes.put(tax.code(), tax.id()));
            warehouseService.findAll().forEach(warehouse -> warehouses.put(warehouse.code(), warehouse.id()));
            warehouses.put("SFAX", warehouseService.create(
                    new WarehouseRequest("SFAX", "Sfax warehouse", "Industrial zone, lot 14", "Sfax", true)).id());

            Long it = category(null, "IT equipment");
            Long computers = category(it, "Computers");
            Long screens = category(it, "Screens and docks");
            Long accessories = category(it, "Accessories");
            Long furniture = category(null, "Office furniture");
            Long services = category(null, "Services");

            goods("LAP-14", "Laptop 14\" business", computers, "2890.000", "2310.000", 5);
            goods("LAP-16", "Laptop 16\" workstation", computers, "4650.000", "3790.000", 3);
            goods("PC-MINI", "Mini desktop PC", computers, "1790.000", "1390.000", 4);
            goods("MON-27", "Monitor 27\" QHD", screens, "890.000", "640.000", 8);
            goods("DOC-USBC", "USB-C docking station", screens, "420.000", "285.000", 10);
            goods("KEY-WL", "Wireless keyboard", accessories, "119.000", "72.000", 15);
            goods("MOU-WL", "Wireless mouse", accessories, "69.000", "38.000", 20);
            goods("HEA-PRO", "Headset with microphone", accessories, "245.000", "158.000", 10);
            goods("CAM-HD", "HD webcam", accessories, "189.000", "121.000", 10);
            goods("CAB-HDMI", "HDMI cable 2 m", accessories, "24.500", "9.800", 50);
            goods("DSK-160", "Desk 160 x 80 cm", furniture, "640.000", "415.000", 4);
            goods("CHR-ERG", "Ergonomic chair", furniture, "720.000", "470.000", 6);
            goods("LMP-LED", "LED desk lamp", furniture, "95.000", "52.000", 10);
            goods("CAB-MET", "Metal cabinet", furniture, "510.000", "345.000", 3);
            service("SRV-INST", "Installation on site", services, "85.000");
            service("SRV-MAINT", "Maintenance, per hour", services, "70.000");

            on(20, () -> stockService.adjust(new StockAdjustmentRequest(products.get("LMP-LED"),
                    warehouses.get("MAIN"), new BigDecimal("-2"), "2 lamps broken in the warehouse"),
                    users.get("stock")));
        }

        private Long category(Long parentId, String name) {
            return productCategoryService.create(new CreateProductCategory(parentId, name)).id();
        }

        private void goods(String sku, String name, Long categoryId, String sale, String purchase, int reorder) {
            product(sku, name, ProductType.GOODS, categoryId, "PCS", sale, purchase, reorder);
        }

        private void service(String sku, String name, Long categoryId, String sale) {
            product(sku, name, ProductType.SERVICE, categoryId, "HOUR", sale, "0", 0);
        }

        private void product(String sku, String name, ProductType type, Long categoryId, String unit,
                             String sale, String purchase, int reorder) {
            products.put(sku, productService.create(new CreateProduct(sku, name, null, type, categoryId,
                    units.get(unit), taxes.get("VAT19"), money(sale), money(purchase),
                    BigDecimal.valueOf(reorder))).id());
        }

        // ---------- partners ----------

        private void partners() {
            supplier("SUP-01", "TechDistrib", "Tunis", 30);
            supplier("SUP-02", "OfficeLine Furniture", "Sousse", 45);
            supplier("SUP-03", "AccessPro Import", "Sfax", 30);
            customer("CUS-01", "Medina Consulting", "Tunis", 30, "60000.000");
            customer("CUS-02", "Clinique El Amal", "Sousse", 45, "80000.000");
            customer("CUS-03", "Lycée Ibn Rochd", "Nabeul", 60, "50000.000");
            customer("CUS-04", "Atlas Travel", "Tunis", 30, "25000.000");
            customer("CUS-05", "Carthage Architects", "La Marsa", 30, "40000.000");
            customer("CUS-06", "BlueSoft Studio", "Ariana", 15, null);
            customer("CUS-07", "Hôtel Les Jasmins", "Hammamet", 30, "45000.000");
        }

        private void supplier(String code, String name, String city, int terms) {
            partner(code, name, city, terms, null, false);
        }

        private void customer(String code, String name, String city, int terms, String creditLimit) {
            partner(code, name, city, terms, creditLimit, true);
        }

        private void partner(String code, String name, String city, int terms, String creditLimit, boolean customer) {
            partners.put(code, partnerService.create(new PartnerRequest(code, name, customer, !customer,
                    "DEMO-" + code, code.toLowerCase(Locale.ROOT) + "@partner.example", null, "12 Main street",
                    city, "Tunisia", terms, money(creditLimit), null)).id());
        }

        // ---------- the entries typed by the accountant ----------

        private void accounting() {
            accountService.findAll().forEach(this::remember);
            remember(accountService.create(new AccountRequest("613", "Rent", AccountType.EXPENSE, true)));
            remember(accountService.create(new AccountRequest("606", "Electricity and water", AccountType.EXPENSE, true)));

            on(125, () -> entry(125, "Capital paid by the partners", "512", "101", "180000.000"));
            for (int day : new int[]{110, 80, 50, 20}) {
                on(day, () -> entry(day, "Office and warehouse rent", "613", "512", "3200.000"));
            }
            on(65, () -> entry(65, "Electricity bill", "606", "512", "486.300"));
            on(8, () -> entry(8, "Electricity bill", "606", "512", "512.750"));
        }

        private void remember(AccountResponse account) {
            accounts.put(account.code(), account.id());
        }

        private void entry(int daysAgo, String description, String debit, String credit, String amount) {
            journalEntryService.create(new JournalEntryRequest(ago(daysAgo), description, List.of(
                    new JournalEntryLineRequest(accounts.get(debit), money(amount), null),
                    new JournalEntryLineRequest(accounts.get(credit), null, money(amount)))), users.get("books"));
        }

        // ---------- purchases ----------

        private void purchases() {
            buy(120, "SUP-01", "MAIN", item("LAP-14", 24), item("MON-27", 30), item("DOC-USBC", 25))
                    .receive(113).bill(112, 30, "TD-4471").pay(84);
            buy(116, "SUP-02", "MAIN", item("DSK-160", 18), item("CHR-ERG", 34), item("LMP-LED", 30), item("CAB-MET", 8))
                    .receive(108).bill(107, 45, "OL-1180").pay(63);
            buy(112, "SUP-03", "MAIN", item("KEY-WL", 50), item("MOU-WL", 60), item("HEA-PRO", 30), item("CAB-HDMI", 120))
                    .receive(106).bill(105, 30, "AP-20931").pay(76);
            buy(58, "SUP-01", "MAIN", item("LAP-16", 9), item("PC-MINI", 12), item("MON-27", 10))
                    .receive(51).bill(50, 53, "TD-4630").payPart(18, "30000.000");
            buy(34, "SUP-03", "SFAX", item("KEY-WL", 20), item("MOU-WL", 25), item("CAM-HD", 18))
                    .receive(27).bill(26, 23, "AP-21377");
            buy(16, "SUP-01", "MAIN", item("LAP-14", 10), item("DOC-USBC", 12))
                    .receivePart(7, item("LAP-14", 6)).bill(6, 30, "TD-4702");
            buy(5, "SUP-02", "MAIN", item("CHR-ERG", 15), item("DSK-160", 8));
            // decided too fast, then stopped
            Purchase stopped = buy(40, "SUP-02", "MAIN", item("CAB-MET", 20));
            on(39, () -> purchaseOrderService.cancel(stopped.id));
            on(1, () -> createOrder(1, "SUP-03", "MAIN", item("HEA-PRO", 20), item("CAB-HDMI", 80)));
        }

        private Purchase buy(int daysAgo, String supplier, String warehouse, Item... items) {
            Purchase purchase = new Purchase(supplier);
            on(daysAgo, () -> {
                purchase.id = createOrder(daysAgo, supplier, warehouse, items);
                purchaseOrderService.confirm(purchase.id);
            });
            return purchase;
        }

        private Long createOrder(int daysAgo, String supplier, String warehouse, Item... items) {
            return purchaseOrderService.create(new PurchaseOrderRequest(partners.get(supplier),
                    warehouses.get(warehouse), ago(daysAgo), ago(daysAgo - 9), null,
                    Arrays.stream(items).map(item -> new PurchaseOrderLineRequest(products.get(item.sku()),
                            new BigDecimal(item.quantity()), null)).toList()), users.get("buyer")).id();
        }

        @RequiredArgsConstructor
        private class Purchase {
            private final String supplier;
            private Long id;
            private SupplierBillResponse bill;

            Purchase receive(int daysAgo) {
                return receivePart(daysAgo);
            }

            // no item = everything
            Purchase receivePart(int daysAgo, Item... items) {
                on(daysAgo, () -> goodsReceiptService.create(new GoodsReceiptRequest(id, ago(daysAgo), null,
                        purchaseOrderService.findOne(id).lines().stream()
                                .filter(line -> items.length == 0 || find(items, line.sku()) != null)
                                .map(line -> new GoodsReceiptLineRequest(line.id(), items.length == 0
                                        ? line.quantity() : new BigDecimal(find(items, line.sku()).quantity())))
                                .toList()), users.get("stock")));
                return this;
            }

            // what has arrived, at the prices of the order
            Purchase bill(int daysAgo, int terms, String reference) {
                on(daysAgo, () -> {
                    List<PurchaseOrderLineResponse> arrived = purchaseOrderService.findOne(id).lines().stream()
                            .filter(line -> line.receivedQty().signum() > 0).toList();
                    BigDecimal total = arrived.stream()
                            .map(line -> LineAmounts.of(line.receivedQty(), line.unitPrice(), BigDecimal.ZERO,
                                    line.taxRate()).total())
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    bill = supplierBillService.create(new SupplierBillRequest(id, reference, ago(daysAgo),
                            ago(daysAgo).plusDays(terms), total, null, arrived.stream()
                            .map(line -> new SupplierBillLineRequest(line.id(), line.receivedQty())).toList()),
                            users.get("books"));
                });
                return this;
            }

            void pay(int daysAgo) {
                payPart(daysAgo, null);
            }

            void payPart(int daysAgo, String amount) {
                on(daysAgo, () -> supplierPaymentService.create(new SupplierPaymentRequest(partners.get(supplier),
                        ago(daysAgo), BANK_TRANSFER, "VIR-" + bill.number(), null,
                        List.of(new SupplierPaymentLineRequest(bill.id(),
                                amount == null ? bill.remaining() : money(amount)))), users.get("books")));
            }
        }

        // ---------- sales ----------

        private void sales() {
            sell(102, "CUS-01", item("LAP-14", 5), item("DOC-USBC", 5), item("MON-27", 5), item("SRV-INST", 4))
                    .deliver(98).invoice(97).pay(70, BANK_TRANSFER);
            sell(96, "CUS-05", item("DSK-160", 6), item("CHR-ERG", 6, "5"), item("LMP-LED", 6))
                    .deliver(91).invoice(91).pay(62, CHEQUE);
            sell(88, "CUS-02", item("MON-27", 8, "10"), item("KEY-WL", 12), item("MOU-WL", 12), item("CAB-HDMI", 20))
                    .deliver(83).invoice(82).pay(40, BANK_TRANSFER);
            sell(74, "CUS-06", item("LAP-14", 4), item("HEA-PRO", 6))
                    .deliver(71).invoice(71).pay(58, CARD)
                    // two headsets come back: credit note, then the money
                    .takeBack(52, "HEA-PRO", "2", "Two headsets don't work").credit(51, "HEA-PRO", "2",
                            "Return of two headsets").refund(48);
            // late, a part is paid
            sell(66, "CUS-04", item("LAP-14", 3), item("CHR-ERG", 4), item("LMP-LED", 4))
                    .deliver(62).invoice(61).payPart(35, "5000.000", CHEQUE);
            sell(57, "CUS-07", item("CHR-ERG", 10, "8"), item("LMP-LED", 10), item("CAB-MET", 3))
                    .deliver(50).invoice(49);
            sell(49, "CUS-03", item("PC-MINI", 7, "5"), item("KEY-WL", 10), item("MOU-WL", 10), item("SRV-INST", 6))
                    .deliver(43).invoice(42);
            sell(44, "CUS-01", item("LAP-16", 3), item("DOC-USBC", 4))
                    .deliver(40).invoice(39).pay(11, BANK_TRANSFER);
            sell(33, "CUS-06", item("CAB-HDMI", 30), item("SRV-MAINT", 6))
                    .deliver(31).invoice(31).pay(29, CASH);
            sell(25, "CUS-02", item("LAP-14", 6, "5"), item("MON-27", 6), item("HEA-PRO", 8))
                    .deliver(19).invoice(18).payPart(4, "12000.000", BANK_TRANSFER);
            sell(17, "CUS-05", item("LAP-16", 2), item("MON-27", 4), item("SRV-INST", 3))
                    .deliver(12).invoice(11)
                    .credit(9, "SRV-INST", "1", "Installation shorter than planned");
            sell(9, "CUS-07", item("PC-MINI", 2), item("KEY-WL", 6), item("MOU-WL", 6))
                    .deliver(4).invoice(3);
            // still to do
            sell(12, "CUS-03", item("DSK-160", 8), item("CHR-ERG", 8))
                    .deliverPart(3, item("DSK-160", 5), item("CHR-ERG", 8)).invoice(2);
            sell(4, "CUS-01", item("LAP-14", 4), item("DOC-USBC", 6), item("SRV-INST", 2));
            sell(2, "CUS-04", item("MOU-WL", 15), item("KEY-WL", 10));
            Sale stopped = sell(21, "CUS-04", item("PC-MINI", 1));
            on(20, () -> salesOrderService.cancel(stopped.id));
            on(0, () -> createSale(0, "CUS-06", item("MON-27", 3), item("LMP-LED", 3)));
        }

        private Sale sell(int daysAgo, String customer, Item... items) {
            Sale sale = new Sale(customer);
            on(daysAgo, () -> {
                sale.id = createSale(daysAgo, customer, items);
                salesOrderService.confirm(sale.id);
            });
            return sale;
        }

        private Long createSale(int daysAgo, String customer, Item... items) {
            return salesOrderService.create(new SalesOrderRequest(partners.get(customer), warehouses.get("MAIN"),
                    ago(daysAgo), ago(daysAgo - 7), null, Arrays.stream(items)
                    .map(item -> new SalesOrderLineRequest(products.get(item.sku()), new BigDecimal(item.quantity()),
                            null, money(item.discount()))).toList()), users.get("sales")).id();
        }

        @RequiredArgsConstructor
        private class Sale {
            private final String customer;
            private Long id;
            private Long deliveryId;
            private Long invoiceId;

            Sale deliver(int daysAgo) {
                return deliverPart(daysAgo);
            }

            // no item = everything
            Sale deliverPart(int daysAgo, Item... items) {
                on(daysAgo, () -> deliveryId = deliveryService.create(new DeliveryRequest(id, ago(daysAgo), null,
                        salesOrderService.findOne(id).lines().stream()
                                .filter(line -> items.length == 0 || find(items, line.sku()) != null)
                                .map(line -> new DeliveryLineRequest(line.id(), items.length == 0
                                        ? line.quantity() : new BigDecimal(find(items, line.sku()).quantity())))
                                .toList()), users.get("stock")).id());
                return this;
            }

            Sale invoice(int daysAgo) {
                on(daysAgo, () -> {
                    invoiceId = customerInvoiceService.create(new CustomerInvoiceRequest(id, null),
                            users.get("books")).id();
                    invoiceDates.put(invoiceId, ago(daysAgo));
                });
                return this;
            }

            Sale pay(int daysAgo, PaymentMethod method) {
                return payPart(daysAgo, null, method);
            }

            Sale payPart(int daysAgo, String amount, PaymentMethod method) {
                on(daysAgo, () -> customerPaymentService.create(new CustomerPaymentRequest(partners.get(customer),
                        ago(daysAgo), method, null, null, List.of(new CustomerPaymentLineRequest(invoiceId,
                        amount == null ? customerInvoiceService.findOne(invoiceId).remaining() : money(amount)))),
                        users.get("books")));
                return this;
            }

            Sale takeBack(int daysAgo, String sku, String quantity, String reason) {
                on(daysAgo, () -> customerReturnService.create(new CustomerReturnRequest(deliveryId, ago(daysAgo),
                        reason, deliveryService.findOne(deliveryId).lines().stream()
                        .filter(line -> line.sku().equals(sku))
                        .map(line -> new CustomerReturnLineRequest(line.id(), new BigDecimal(quantity)))
                        .toList()), users.get("stock")));
                return this;
            }

            Sale credit(int daysAgo, String sku, String quantity, String reason) {
                on(daysAgo, () -> creditNoteDates.put(creditNoteService.create(new CreditNoteRequest(invoiceId,
                        reason, customerInvoiceService.findOne(invoiceId).lines().stream()
                        .filter(line -> line.sku().equals(sku))
                        .map(line -> new CreditNoteLineRequest(line.id(), new BigDecimal(quantity)))
                        .toList()), users.get("books")).id(), ago(daysAgo)));
                return this;
            }

            // below 0 = we owe this money to the customer
            void refund(int daysAgo) {
                on(daysAgo, () -> customerRefundService.create(new CustomerRefundRequest(invoiceId, ago(daysAgo),
                        BANK_TRANSFER, null, customerInvoiceService.findOne(invoiceId).remaining().negate(), null),
                        users.get("books")));
            }
        }

        private Item find(Item[] items, String sku) {
            return Arrays.stream(items).filter(item -> item.sku().equals(sku)).findFirst().orElse(null);
        }

        // ---------- dates ----------

        // The services write "now" in some places. The database was empty before, so every row here is ours.
        private void moveToThePast() {
            entityManager.flush();
            invoiceDates.forEach((id, date) -> {
                jdbc.update("UPDATE customer_invoice SET due_date = due_date - (issue_date - ?::date), issue_date = ? WHERE id = ?",
                        date, date, id);
                moveEntry("CUSTOMER_INVOICE", id, date);
            });
            creditNoteDates.forEach((id, date) -> {
                jdbc.update("UPDATE credit_note SET issue_date = ? WHERE id = ?", date, id);
                moveEntry("CREDIT_NOTE", id, date);
            });

            Map.of("purchase_order", "order_date", "goods_receipt", "receipt_date", "supplier_bill", "bill_date",
                    "supplier_payment", "payment_date", "sales_order", "order_date", "delivery", "delivery_date",
                    "customer_invoice", "issue_date", "customer_payment", "payment_date",
                    "customer_refund", "refund_date", "customer_return", "return_date").forEach(this::moveCreation);
            moveCreation("credit_note", "issue_date");
            moveCreation("journal_entry", "entry_date");
            for (String orders : List.of("purchase_order", "sales_order")) {
                jdbc.update("UPDATE " + orders + " SET confirmed_at = created_at WHERE confirmed_at IS NOT NULL");
            }

            moveMovements("goods_receipt_line", "goods_receipt");
            moveMovements("delivery_line", "delivery");
            moveMovements("customer_return_line", "customer_return");
            jdbc.update("UPDATE stock_movement SET created_at = least(now(), ?::date + time '09:00') WHERE type = 'ADJUSTMENT'",
                    ago(20));
            entityManager.clear(); // what Hibernate remembers has the old dates
        }

        private void moveEntry(String sourceType, Long sourceId, LocalDate date) {
            jdbc.update("UPDATE journal_entry SET entry_date = ? WHERE source_type = ? AND source_id = ?",
                    date, sourceType, sourceId);
        }

        private void moveCreation(String table, String dateColumn) {
            jdbc.update("UPDATE " + table + " SET created_at = least(now(), " + dateColumn + " + time '09:00')");
        }

        private void moveMovements(String lineTable, String documentTable) {
            jdbc.update("UPDATE stock_movement m SET created_at = d.created_at FROM " + lineTable + " l JOIN "
                    + documentTable + " d ON d.id = l." + documentTable + "_id WHERE m." + lineTable + "_id = l.id");
        }
    }
}
