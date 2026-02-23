# Changelog – Improvements Applied

This document lists the changes made to the HibernateDesktopRepo project, with brief explanations. The improvements respect the existing layered architecture (View → Controller → Service → DAO) and design patterns (MVC, DTO, Service layer).

---

## 1. Client layer

### 1.1 `ClientService.retreive()` implemented

- **File:** `service/ClientService.java`
- **Change:** The method no longer returns `null`. It uses `ClientDAO.findAll()` and maps each `Client` to `ClientDTO` via `fromClient()`, then returns the list.
- **Reason:** The interface promised a list of all clients; the implementation was missing. This allows future features (e.g. a client list or combo in the command form) to use the same service.

### 1.2 `ClientDAO.findAll()` added

- **File:** `dao/ClientDAO.java`
- **Change:** New method `findAll()` that runs the HQL query `from Client` and returns all clients. Uses `getResultList()` (Hibernate 6) and try-with-resources for the session.
- **Reason:** Needed to support `ClientService.retreive()` and to keep persistence logic in the DAO.

### 1.3 `ClientDAO` – try-with-resources and structure

- **File:** `dao/ClientDAO.java`
- **Change:** All methods now open the session with try-with-resources (`try (Session session = ...)`). Transaction is started inside the try; on exception, transaction is rolled back. Removed manual `session.close()`. Added null check in `delete(Client)`.
- **Reason:** Ensures sessions are always closed and avoids leaks when exceptions occur. Aligns with standard Java resource management.

### 1.4 `ClientNotFoundException` fixed

- **File:** `exception/ClientNotFoundException.java`
- **Change:** Constructor now calls `super(message)`. Removed the custom `message` field and the override of `getMessage()`.
- **Reason:** Previously `getMessage()` could return `null` because the parent’s message was never set. Using `super(message)` guarantees correct behaviour for all code that uses `getMessage()` or prints the exception.

---

## 2. Commande (order) layer

### 2.1 Date format corrected in `Form_Commande`

- **File:** `view/Form_Commande.java`
- **Change:** All uses of `SimpleDateFormat("yyyy-mm-dd")` were replaced with `"yyyy-MM-dd"`.
- **Reason:** In `SimpleDateFormat`, `mm` is minutes and `MM` is month. Using `mm` led to invalid or wrong dates. The mask `####-##-##` is for `yyyy-MM-dd`, so parsing must use the same pattern.

### 2.2 Typo in message

- **File:** `view/Form_Commande.java`
- **Change:** Message text "Quantité insuffisante en **stocl**!" → "Quantité insuffisante en **stock**!".
- **Reason:** Spelling correction for user-facing message.

### 2.3 “Supprimer ligne” (Remove line) in order form

- **Files:** `view/Form_Commande.java`, `service/CommandeService.java`, `controller/CommandeController.java`
- **Change:**
  - **CommandeService:** New method `removeLigneByProduitId(int produitId)` that removes the line for that product from the current command DTO and recalculates the total.
  - **CommandeController:** New method `removeLigneByProduitId(int produitId)` delegating to the service.
  - **Form_Commande:** New button “Supprimer ligne” that gets the selected table row, reads the product id (first column), calls the controller to remove the line, removes the row from the table, and refreshes the total.
- **Reason:** Users can remove a line from the current order before saving, improving usability.

### 2.4 `CommandeDAO` – try-with-resources

- **File:** `dao/CommandeDAO.java`
- **Change:** `create(Commande)` now uses try-with-resources for the session. Transaction commit/rollback handled inside the try block.
- **Reason:** Same as for ClientDAO: reliable session closure and transaction handling.

### 2.5 `CommandeServiceInterface` added

- **Files:** `service/CommandeServiceInterface.java`, `service/CommandeService.java`
- **Change:** New interface declaring `getCommandeDTO()`, `addLigne()`, `addClient()`, `removeLigneByProduitId()`, `save()`, `initialiserCommande()`. `CommandeService` implements this interface; `createCommandDTO()` remains static and is not in the interface.
- **Reason:** Aligns with `ClientServiceInterface` and `ProduitServiceInterface` for consistency and easier testing/mocking.

### 2.6 Debug `System.out` removed

- **File:** `view/Form_Commande.java`
- **Change:** Removed `System.out.println` calls used for debugging in the save and date handlers.
- **Reason:** Cleaner production code; logging should be done with a proper logging framework if needed.

### 2.7 Order total and subtotal always 0 (loaded from DB)

- **Files:** `service/Ligne_CommandeService.java`, `service/CommandeService.java`
- **Change:**
  - In **Ligne_CommandeService.fromLigne():** `sous_total` is not persisted (`@Transient` on the entity). When building the DTO from an entity loaded from the DB, it is now **computed** as `quantite * produit.getPrix()` instead of using `ligne.getSous_total()` (which was always 0).
  - In **CommandeService.fromCommande():** `total` is not persisted. The DTO total is now **computed** as the sum of all line DTOs’ `sous_total` after building the lines, instead of using `c.getTotal()`.
- **Reason:** Entities use `@Transient` for `total` and `sous_total`; these are never stored. When orders are loaded from the database (order list or “Voir détail”), the entities had 0 for these fields. Computing them when mapping to DTOs ensures the order list and detail views show correct totals and subtotals.

### 2.8 Commande list and detail (DAO, Service, view_v1)

- **Files:** `dao/CommandeDAO.java`, `service/CommandeService.java`, `service/CommandeServiceInterface.java`, `controller/CommandeController.java`, `controller/ClientController.java`, `view_v1/OrdersPanel.java`
- **Change:**
  - **CommandeDAO:** Added `findAll()` and `findById(int id)` with try-with-resources. In `findAll()`, after `getResultList()`, the code touches `c.getClient().getNom()`, `c.getLignes()`, and for each line `l.getProduit().getLibelle()` while the session is still open so lazy associations are loaded and **LazyInitializationException** is avoided when the list is displayed.
  - **CommandeService / Interface:** Added `listAll()`, `getCommandeDTOById(int id)`, and use of `fromCommande()` / `Ligne_CommandeService.fromLigne()` for mapping entities to DTOs.
  - **CommandeController:** New methods to list orders and get order DTO by id.
  - **ClientController:** Added `getListClients()` for use in view_v1 (e.g. client combo in order form).
- **Reason:** The new view_v1 “Orders” tab needs to list all orders and open “Voir détail” with full commande data (client, lines, products). Loading lazy associations inside the DAO session avoids LazyInitializationException when the UI accesses them later.

### 2.9 Form_Commande layout and behaviour

- **File:** `view/Form_Commande.java`
- **Change:**
  - Frame is resizable and sized from screen dimensions (e.g. 80% width/height).
  - Order lines table is non-editable (user cannot edit cells directly).
  - Client selection uses search-by-id plus combo listing clients.
  - Main content wrapped in a `JScrollPane` (e.g. 720×720) with proper scrolling.
  - Layout uses constants for spacing (e.g. `GAP`, `LABEL_W`) for consistency.
- **Reason:** Better usability and layout on different screen sizes; clearer client choice and readable order lines.

### 2.10 Form_Commande – search for clients and products, placeholder, first result by default

- **File:** `view/Form_Commande.java`
- **Change:**
  - **Product search:** Added “Recherche produit” field above “Produits en stock”; filters the product combo by id, libellé, prix, qté stock. Uses `DocumentListener` so filtering reacts to typing and paste. `loadProduits()` / `filterProductCombo()` / `applyProductFilter()` keep a full product list and filter in memory.
  - **Client search:** Client combo now has placeholder “Sélectionner un client” as first item (combo type `JComboBox<Object>`). Same filtering behaviour as products; client search uses `DocumentListener` instead of `KeyListener`. When no client matches, placeholder is selected and Nom/Capital/Adresse are cleared; when at least one matches, the **first result is selected by default**.
  - **Products:** When no product matches, “Sélectionner un produit” is selected and Désignation/Prix are cleared; when at least one matches, the **first result is selected by default**.
  - **Total label:** Added spacing (GAP) between the “Total Commande” label and the total field for consistency with other fields.
- **Reason:** Faster selection in long lists; consistent behaviour between clients and products; clear “nothing found” state; first result selected by default during search.

---

## 3. Produit (product) layer

### 3.1 `ProduitDAO` – Hibernate 6 and try-with-resources

- **File:** `dao/ProduitDAO.java`
- **Change:**
  - Replaced deprecated `query.list()` with `query.getResultList()` and used typed query `createQuery("from Produit P where P.qtstock > 0", Produit.class)`.
  - All methods now use try-with-resources for the session and proper transaction handling.
  - Removed unused import `Client`.
- **Reason:** `list()` is deprecated in Hibernate 6; `getResultList()` is the correct API. Try-with-resources avoids session leaks.

### 3.2 `ProduitDAO` – full CRUD

- **File:** `dao/ProduitDAO.java`
- **Change:** New methods: `findAll()` (all products), `findById(int id)`, `create(Produit)`, `update(Produit)`, `delete(Produit)` (returns boolean). All use try-with-resources and consistent transaction handling.
- **Reason:** Needed for product management (create, update, delete, get by id) from service and UI.

### 3.3 `ProduitService` and `ProduitServiceInterface` – full CRUD

- **Files:** `service/ProduitServiceInterface.java`, `service/ProduitService.java`
- **Change:**
  - **Interface:** Added `findAll()`, `create(ProduitDTO)`, `update(ProduitDTO, int id)`, `delete(int id)`, `getProduitDTO(int id)`.
  - **Service:** Implemented these methods using `ProduitDAO`, with DTO↔entity mapping via `fromProduit`/`toProduit`. `getProduitDTO(id)` throws `ProduitNotFoundException` when the product is not found. Removed unused imports.
- **Reason:** Expose product CRUD at the service layer in line with the rest of the application.

### 3.4 `ProduitNotFoundException` added

- **File:** `exception/ProduitNotFoundException.java`
- **Change:** New runtime exception with constructor `ProduitNotFoundException(String message)` calling `super(message)`.
- **Reason:** Same pattern as `ClientNotFoundException`; used when a product is not found by id (e.g. in `ProduitService.getProduitDTO()`).

### 3.5 `ProduitController` – product CRUD

- **File:** `controller/ProduitController.java`
- **Change:** New methods: `getAllProduitsForManagement()` (all products), `createProduit(ProduitDTO)`, `updateProduit(ProduitDTO, int id)`, `deleteProduit(int id)`, `getProduitDTO(int id)`. `getAllProduit()` kept for “in stock” list (used by command form). Cleaned up formatting and removed unused imports.
- **Reason:** Controllers expose service operations to the view; product form needs create, update, delete, and get by id.

### 3.6 `Form_Produit` (Gestion Produit) added

- **File:** `view/Form_Produit.java`
- **Change:** New Swing form for product management, following the same style as `Form_Client`:
  - Search by Id (Chercher), Nouveau, Ajouter, Modifier, Supprimer.
  - Fields: Id, Libellé, Prix, Qté stock.
  - Validation: id integer, prix float, qtstock integer, libellé non-empty.
  - Uses `ProduitController` for all operations; shows messages for success and errors (including `ProduitNotFoundException`).
- **Reason:** Previously there was no UI to manage products; they could only be used in orders. This completes CRUD for products.

### 3.7 `Produit` entity – setter name

- **File:** `bo/Produit.java`
- **Change:** Method `setCommandes(List<Ligne_Commande>)` renamed to `setLignes(List<Ligne_Commande>)`.
- **Reason:** The field is `lignes`; the setter name should match. Avoids confusion and aligns with `getLignes()`.

---

## 4. Main form and application behaviour

### 4.1 Menu bar and “Gestion Produit”

- **File:** `view/Form_Main.java`
- **Change:**
  - Menu bar is now set with `setJMenuBar(menuBar)` instead of adding it to the content pane with fixed bounds. Removed `menuBar.setBounds(...)`.
  - New menu item “Gestion Produit” that opens `Form_Produit`.
  - Removed unused imports (`LineBorder`, `Color`). Simplified action listeners (e.g. lambdas where appropriate).
- **Reason:** `setJMenuBar()` is the correct way to attach a menu bar to a JFrame and ensures correct layout on all look-and-feels. “Gestion Produit” gives access to the new product form.

### 4.2 Exit code on “Fermer”

- **File:** `view/Form_Main.java`
- **Change:** “Fermer” menu item now calls `System.exit(0)` instead of `System.exit(1)`.
- **Reason:** Convention is that `0` means normal termination and non-zero means error. Closing the app is a normal exit.

---

## 5. view_v1 – new main UI

### 5.1 MainFrameV1 and entry point

- **Files:** `view_v1/MainFrameV1.java`, `App.java`, `pom.xml`
- **Change:** New main window **MainFrameV1** with a tabbed pane (Clients, Produits, Commandes, Stock, Paiements, Prêts). Each tab has list + CRUD. **App** and **pom.xml** `mainClass` now launch `view_v1.MainFrameV1` instead of `view.Form_Main`.
- **Reason:** Single-window interface for all entities.

### 5.2 view_v1 panels and dialogs

- **Files:** `view_v1/` panels (ClientsPanel, ProductsPanel, OrdersPanel, StockPanel, PaymentsPanel, LoansPanel) and dialogs (ClientDialog, ProductDialog, OrderDetailDialog, StockAdjustDialog, etc.).
- **Change:** Panels load data via controllers and open dialogs for create/edit/detail; data integrity checks (e.g. cannot delete client with orders) applied.
- **Reason:** Complete CRUD and workflows from the new UI.

### 5.3 Dialog owner (NullPointerException fix)

- **Files:** `view_v1/ClientDialog.java`, `view_v1/ProductDialog.java`, `view_v1/StockAdjustDialog.java`
- **Change:** Dialogs now resolve owner via `SwingUtilities.getWindowAncestor(this)` from the calling panel when needed, so the dialog is properly parented (Payments/Loans already used this pattern).
- **Reason:** Passing main frame as owner from a tab panel caused NPE; using the panel’s window ancestor gives a valid owner and correct modal behaviour.

### 5.4 Search field in view_v1 panels

- **Files:** `view_v1/ClientsPanel.java`, `view_v1/ProductsPanel.java`, `view_v1/OrdersPanel.java`, `view_v1/StockPanel.java`, `view_v1/PaymentsPanel.java`, `view_v1/LoansPanel.java`
- **Change:** Each panel has a “Rechercher :” label and `JTextField` above the buttons. A `DocumentListener` on the field filters the table in memory: the full list is loaded once, then `applyFilter()` shows only rows matching the search text (by id, name, libellé, date, amount, etc. depending on the panel). Empty search shows all rows.
- **Reason:** Users can quickly narrow the list without reloading from the database.

---

## 6. Paiement and Prêt (payments and loans)

- **Files:** `bo/Paiement.java`, `bo/Pret.java`; DTOs; `dao/PaiementDAO.java`, `dao/PretDAO.java`; `service/PaiementService*.java`, `service/PretService*.java`; `controller/PaiementController.java`, `controller/PretController.java`; view_v1 PaymentsPanel, LoansPanel and dialogs.
- **Change:** Full stack for **Paiement** and **Pret**: entities, DTOs, DAOs (try-with-resources), service interfaces and implementations, controllers, and integration in view_v1.
- **Reason:** Support payment and loan management in the new main UI.

---

## 7. Summary table

| Area            | Change                                              | File(s) |
|----------------|------------------------------------------------------|---------|
| Client         | Implement `retreive()`; add `ClientDAO.findAll()`     | ClientService, ClientDAO |
| Client         | Try-with-resources in ClientDAO                      | ClientDAO |
| Client         | Fix ClientNotFoundException (super(message))        | ClientNotFoundException |
| Commande       | Date format yyyy-MM-dd                               | Form_Commande |
| Commande       | Typo “stocl” → “stock”                               | Form_Commande |
| Commande       | “Supprimer ligne” button + service/controller       | Form_Commande, CommandeService, CommandeController |
| Commande       | Try-with-resources in CommandeDAO                    | CommandeDAO |
| Commande       | Add CommandeServiceInterface                         | CommandeServiceInterface, CommandeService |
| Commande       | Remove debug System.out                              | Form_Commande |
| Commande       | Total/subtotal computed in DTO mapping (not from entity)| Ligne_CommandeService, CommandeService |
| Commande       | List/detail: findAll, findById, lazy load in DAO      | CommandeDAO, CommandeService, CommandeController, ClientController |
| Commande       | Form_Commande layout (resizable, scroll, combo, spacing)| Form_Commande |
| Commande       | Form_Commande: search client/product, placeholder, first result by default | Form_Commande |
| view_v1        | MainFrameV1, tabs, panels, dialogs; entry point       | MainFrameV1, App, pom.xml |
| view_v1        | Dialog owner via getWindowAncestor                    | ClientDialog, ProductDialog, StockAdjustDialog |
| view_v1        | Search field in each panel (filter table in memory)  | ClientsPanel, ProductsPanel, OrdersPanel, StockPanel, PaymentsPanel, LoansPanel |
| Paiement/Prêt  | Entities, DTOs, DAOs, Services, Controllers, view_v1  | bo, dto, dao, service, controller, view_v1 |
| Produit        | getResultList(), try-with-resources, full CRUD in DAO| ProduitDAO |
| Produit        | Full CRUD in ProduitService + interface              | ProduitService, ProduitServiceInterface |
| Produit        | ProduitNotFoundException                             | exception/ProduitNotFoundException |
| Produit        | ProduitController CRUD methods                        | ProduitController |
| Produit        | New Form_Produit                                     | Form_Produit |
| Produit        | setCommandes → setLignes in Produit entity           | bo/Produit |
| Main           | setJMenuBar, “Gestion Produit”, exit(0)              | Form_Main |

---

## How to run after these changes

- **Database:** Create MySQL database `mydb` (or the name in `dao/hibernate.cfg.xml`). Configure URL, username, and password in `hibernate.cfg.xml`. With `hbm2ddl.auto=update`, tables are created/updated on first run.
- **Run:** From project root: `mvn compile exec:java`. The default main class is **`view_v1.MainFrameV1`** (tabs: Clients, Produits, Commandes, Stock, Paiements, Prêts). The previous main window is `view.Form_Main`.
- **Menu:** Use “Gestion Client”, “Gestion Commande”, and “Gestion Produit” from the main window. Use “Fermer” to exit with code 0.

These updates keep the existing architecture and patterns while fixing bugs, completing missing implementations, adding product/client/order/payment/loan management, view_v1 as the new main UI, and safer resource and exception handling.
