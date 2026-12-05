# CMart Modules — full build checklist

Status key: **Done** · **Partial** · **Todo**

Use this as the master tick list while building. Phase order and outcomes live in [SMART_POS_ROADMAP.md](SMART_POS_ROADMAP.md). Log finishes in [CHANGELOG.md](CHANGELOG.md).

---

## Phase status (roadmap)

| Phase | Focus | Status |
|-------|--------|--------|
| Phase 1 | Harden existing modules (SQL, stock, validation, shortcuts) | Done (core) |
| Phase 2 | Smart Sales (barcode, discount, pay methods, hold, refund, tax) | Done (core) |
| Phase 3 | Inventory & purchasing | Done (core: PO partial receive, pack size, tax flag, stock adj) |
| Phase 4 | Owner dashboard, login, profit, backup | Done (core: charts, payables/outstanding CSV, attendance) |
| Phase 5 | Speed & UX polish | Done (theme, cache, beep, shortcuts, onboarding, 2nd display) |
| Phase 6 | Smart extras (mobile, multi-store, loyalty) | Stub only (placeholder hub) |

---

## Current desktop modules (quick map)

| Module | Package / files | Status | Notes |
|--------|-----------------|--------|-------|
| Home shell | `ui/shell/HomeFrame`, `PanelLoader`, `ui/theme/*` | Done | Role-filtered nav + header ops + Settings / Sign out |
| Login & roles | `ui/auth/LoginFrame`, `security/*`, `AuthService` | Done | PBKDF2; SUPER_ADMIN / STORE_OWNER / CASHIER / STORE_KEEPER |
| Settings | `ui/settings/SettingsPanel`, `SettingService` | Done | Shop options + per-user recovery code |
| Customers | `ui/customer/CustomerPanel` + Dao/Service | Done | Panel uses service only (PreparedStatement in DAO) |
| Suppliers | `ui/supplier/SupplierPanel` + Dao/Service | Done | Same layered pattern as customers |
| Employees | `ui/employee/EmployeePanel` + Dao/Service | Done | People CRUD + optional `app_user_id` link |
| Attendance | `ui/attendance/AttendancePanel` | Done | Clock in/out + today list (`ATTENDANCE`) |
| Products | `ui/product/ProductPanel` + Dao/Service | Done | Pack size, taxable, margin %, low-stock row badges |
| Users admin | `ui/admin/UsersPanel` + `UserAdminService` | Done | Owner creates staff + reset password (no support call) |
| Sales | `ui/sale/SalePanel` + `SaleService` / `SaleDao` | Done | Pack qty, per-product tax, product cache, beep, customer display |
| Invoices | `ui/invoice/InvoicePanel` + `InvoiceService` | Done | Filter + reprint + payment history + collect |
| Returns | `ui/refund/RefundPanel` + `ReturnService` | Done | Load invoice lines → refund qty → restock |
| Cashier shift | `ui/shift/ShiftPanel` + `ShiftService` | Done | Expected cash uses `sales.created_at` window |
| Purchase | `ui/purchase/PurchasePanel` + `PurchaseService` | Done | Create PO + partial/full receive (`qty_received`) |
| Dashboard | `ui/dashboard/DashboardPanel` + Backup | Done | Snapshot bars + sales / dues / low stock / top products |
| Reports | `ui/report/*`, `resources/reports/*` | Done | Jasper + BusinessOps + outstanding/payables CSV |
| Database | `config` + `SchemaMigrator`, `sql/pos.sql` | Done | Schema v8: pack/taxable/qty_received/attendance/theme |

---

## 1. Shell / Home

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Home welcome screen | Done | `ui/shell/HomeFrame` |
| Left nav menus | Done | Role-filtered toggles |
| Welcome cards | Done | Sale, Invoice, Product, People, Reports |
| Header ops (Returns, Shift, Purchase, Dashboard) | Done | Role-gated header buttons |
| Role-filtered menus | Done | `Permission` + `SessionContext` |
| Branding from Settings | Done | Shop name / tagline |
| Low-stock hint on Home | Done | Uses `STOCK_LOW_THRESHOLD` |
| Global keyboard shortcuts | Done | F5 Sale · F6 Invoice · F7 Products · F8 Returns |

---

## 2. Auth & security

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Login screen | Done | Split brand + form `LoginFrame` (UiTheme) |
| PBKDF2 password hash | Done | `security/PasswordHasher` |
| Roles: SUPER_ADMIN / STORE_OWNER / CASHIER / STORE_KEEPER | Done | `security/Role` (+ legacy ADMIN→STORE_OWNER) |
| Permissions per action | Done | `security/Permission` (+ `SYSTEM`) |
| Change own password | Done | Home → Password; forced when `must_change_password` |
| Forgot password | Done | Recovery PIN (owner/super); staff → Owner Users reset |
| Password policy | Done | Min 8 + letter + number (`PasswordPolicy`) |
| Login lockout | Done | 5 fails → 15 min lock (`failed_login_count` / `locked_until`) |
| Idle auto sign-out | Done | 15 min inactivity on Home |
| Sign out | Done | Clears session → Login |
| Users admin (create / password / role) | Done | Owner self-service; cannot manage Super Admin |
| Role dashboards | Done | Super / Owner / Cashier / Store Keeper views |
| Security audit log | Done | `security_audit` + filterable Super Admin Monitor |
| Super Admin system monitor | Done | Health / audit / errors / unlock / emergency users / ACL / schema / backup-restore |
| App error / fault log | Done | `app_error_log` + stack detail / clear / CSV export |
| Backup history | Done | `backup_log` + Monitor tab |
| Maintenance mode | Done | Blocks non–Super Admin login (`system.maintenance.mode`) |
| Schema status | Done | Monitor → Schema (version + table checklist) |
| Fine-grained action ACL (discount / delete / refund beyond role) | Done | Monitor → ACL toggles; Owner/Super always allowed |

---

## 3. Settings

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Shop name / tagline / receipt footer | Done | `SettingKeys` + `SettingsPanel` |
| Currency symbol | Done | |
| Tax enabled flag | Done | `tax.enabled` |
| Tax rate % | Done | `tax.rate.percent` |
| Allow negative stock | Done | |
| Low-stock threshold | Done | |
| Onboarding wizard (first-run) | Todo | |

---

## 4. Customers

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Add / update / delete | Done | `CustomerPanel` + Service/Dao |
| Search / filter | Done | |
| Jasper report | Partial | Still works; needs refresh |
| Validation (phone, empty name) | Partial | |
| Duplicate check | Todo | |
| Credit balance / outstanding dues | Done | `credit_balance` + credit checkout / invoice collect |
| Customer outstanding report | Partial | Credit due column on Customers table |

---

## 5. Suppliers

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Add / update / delete | Done | `SupplierPanel` + Service/Dao |
| Search / filter | Done | |
| Jasper report | Partial | |
| Link to purchase orders | Done | Via Purchase module |
| Supplier payables report | Todo | |
| Cost vs sell margin view | Todo | |

---

## 6. Employees

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Add / update / delete | Done | `EmployeePanel` + Service/Dao |
| Search / filter | Done | |
| Linked to login users | Partial | People ≠ `app_user` (separate) |
| Attendance | Todo | |

---

## 7. Products

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| CRUD + search | Done | `ProductPanel` + Service/Dao |
| Barcode field | Done | |
| Stock qty | Done | |
| Stock deduct on sale | Done | Via `SaleService` |
| Block sale if stock low | Done | Settings-aware |
| Low-stock list / alerts | Done | Home + Dashboard |
| Categories / brands | Done | Free-text `product.category` |
| Expiry date | Done | `expiry_date` + expiring filter |
| Multi-unit (piece / pack / box) | Done | `product.pack_size` + Sales “Qty in packs” |
| Stock adjustment (damage / expire / recount) | Done | `StockAdjustPanel` + `stock_adjustment` |

---

## 8. Sales (Till)

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Cart add / remove | Done | `SalePanel` |
| Pay & print receipt | Done | |
| Safe invoice number (INID) | Done | Allocated on pay |
| Barcode scan add | Done | |
| Typeahead product search | Done | Find product field |
| Bill discount (Rs / %) | Done | |
| Line discount | Done | Cart line disc column + ACL |
| Live tax on bill | Done | From Settings |
| Per-product tax | Done | `product.taxable` excluded from tax base |
| Pay methods (Cash / Card / Mobile / Mixed) | Done | `PayMethod` |
| Hold / recall bill | Done | F4 / held_sale |
| Shortcuts (Enter / F2 / Esc / F4) | Done | |
| Customer credit / pay later | Done | Underpay → UnPaid/Partial + credit_balance |
| Confirm before clear / remove | Done | |

---

## 9. Invoices

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Search by invoice / customer / status | Done | `InvoicePanel` + `InvoiceService` |
| Reprint receipt | Done | |
| Payment history on invoice | Partial | Collect payment + `customer_payment` ledger |
| Link to returns | Done | Via Returns screen |

---

## 10. Returns / refunds

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Load invoice lines | Done | `RefundPanel` + `ReturnService` |
| Refund qty + reason | Done | |
| Restock product | Done | |
| Refund history view | Done | Invoice + recent returns tables |

---

## 11. Cashier shift

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Open shift + float | Done | `ShiftPanel` + `ShiftService` |
| Close shift + counted cash | Done | |
| Expected vs difference | Done | |
| Sales since open (accurate by datetime) | Partial | Approx; sales date filter weak |

---

## 12. Purchase / inventory in

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Create purchase order | Done | `PurchasePanel` + `PurchaseService` |
| PO lines | Done | |
| Goods received → stock + | Done | |
| List open POs | Done | |
| Supplier price on PO | Partial | Uses product price today |
| Partial receive | Todo | |

---

## 13. Dashboard (owner)

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Recent / today sales total | Done | `DashboardPanel` |
| Unpaid / dues count | Done | |
| Low stock summary | Done | |
| Top products | Done | |
| Charts / graphs | Todo | |

---

## 14. Reports

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| All sales Jasper | Done | `ui/report/*` |
| By-invoice Jasper | Done | |
| Daily / weekly / monthly sales | Done | `BusinessOpsPanel` + `sales.created_at` |
| Profit report (sales − cost − discount) | Done | Uses cart `unit_cost` snapshot |
| Export Excel / CSV | Done | Sales + expenses + reorder CSV |
| End-of-day summary | Done | Pay-method breakout + expenses |

---

## 15. Expenses

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Rent / utilities / wages module | Done | `ExpensePanel` + `expense` table |

---

## 16. Backup

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| MySQL dump backup | Done | `BackupService` (mysqldump on PATH) |
| Restore from backup | Done | Monitor → Restore from .sql (`mysql` on PATH) |

---

## 17. UX polish (Phase 5)

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Product local cache (faster till) | Done | SalePanel TTL + Refresh products |
| Touch / big buttons | Done | Larger Add / Pay / Hold on till |
| Dark / light theme | Done | `ui.theme` via Settings + `UiTheme.applyThemeMode` |
| Sinhala / English | Todo | English only this wave |
| Barcode beep | Done | OK single / error double beep |
| Customer-facing second display | Done | `CustomerDisplayFrame` toggle from Sales |
| First-run onboarding | Done | Shop name / tax / currency dialog |
| 80mm thermal printer | Todo | Keep existing Jasper/print (out of Wave 3) |
| Empty-state helpers | Done | Products / Customers / Invoices / Expenses / Attendance |

---

## 18. Smart extras (Phase 6)

Honest stubs only (option 4). Home → **Extras** opens `ui/phase6/Phase6StubPanel` — no APIs, no fake sync.

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Owner mobile app | Stub | Tile explains separate mobile + API needed |
| WhatsApp / SMS bill | Stub | Needs messaging credentials |
| Multi-store | Stub | Needs store_id redesign |
| Cloud sync | Stub | Needs cloud backend |
| Loyalty points | Stub | Needs ledger + till redeem |
| Bought-together suggestions | Stub | Needs basket analytics |
| Demand forecast | Stub | Needs forecast model |
| Web admin | Stub | Needs separate web stack |

---

## 19. Platform / tech

| Sub-module | Status | Package / notes |
|------------|--------|-----------------|
| Layered packages (`ui → service → dao`) | Done | `src/cmart/` |
| Schema migrator | Done | `db/SchemaMigrator` |
| Config outside source (`db.properties`) | Done | gitignored |
| PreparedStatement everywhere | Partial | Most DAOs done; keep hardening |
| Shared people-form pattern | Todo | Less Customer/Supplier/Employee copy-paste |
| Shared UI theme (`UiTheme`) | Done | |
| Team activity log | Done | `docs/ACTIVITY.md` + Action |
| Automated tests | Partial | JUnit helpers for Wave 1–3 math/validation |
| `.gitignore` for build / private | Done | |

---

## Suggested next build order (remaining)

1. Real Phase 6 products only when you pick one (mobile API, WhatsApp, multi-store, …)  
2. Dedicated 80mm ESC/POS thermal driver (optional)  
3. Sinhala language pack (optional)  

---

## Update checklist (when you finish something)

1. Change **Done / Partial / Todo** in the tables above.  
2. Add a short line under [CHANGELOG.md](CHANGELOG.md).  
3. If it was a roadmap item, mark it in [SMART_POS_ROADMAP.md](SMART_POS_ROADMAP.md).
