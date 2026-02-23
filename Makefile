# Makefile - MVC/Hibernate Projects (4 projets)
# Exécuter : make run-<projet> (materialmvc | hibernate-desktop | clientscrud | clients-crud)

# Répertoire racine des projets
ROOT := $(dir $(abspath $(lastword $(MAKEFILE_LIST))))

# Projets (4 Maven)
MATERIAL_MVC      := MaterialMVC
HIBERNATE_DESKTOP := HibernateDesktopRepo
CLIENTS_CRUD      := ClientsCRUDHibernate
CLIENTS_CRUD_ANT  := ClientsCRUD

# Maven
MVN := mvn

.PHONY: help run-materialmvc run-hibernate-desktop run-clientscrud run-clients-crud \
        build-all clean-all build-materialmvc build-hibernate-desktop build-clientscrud build-clients-crud \
        clean-materialmvc clean-hibernate-desktop clean-clientscrud clean-clients-crud

# Aide par défaut
help:
	@echo "Commandes disponibles (4 projets):"
	@echo "  make run-materialmvc        - Lancer MaterialMVC (Gestion Location)"
	@echo "  make run-hibernate-desktop   - Lancer HibernateDesktopRepo (Order Management)"
	@echo "  make run-clientscrud        - Lancer ClientsCRUD"
	@echo "  make run-clients-crud       - Lancer ClientsCRUDHibernate (Maven)"
	@echo ""
	@echo "  make build-all              - Compiler tous les projets"
	@echo "  make clean-all              - Nettoyer tous les projets"
	@echo ""
	@echo "  make build-materialmvc      - Compiler MaterialMVC"
	@echo "  make build-hibernate-desktop - Compiler HibernateDesktopRepo"
	@echo "  make build-clientscrud      - Compiler ClientsCRUD"
	@echo "  make build-clients-crud     - Compiler ClientsCRUDHibernate"
	@echo ""
	@echo "  make clean-materialmvc      - Nettoyer MaterialMVC"
	@echo "  make clean-hibernate-desktop - Nettoyer HibernateDesktopRepo"
	@echo "  make clean-clientscrud      - Nettoyer ClientsCRUD"
	@echo "  make clean-clients-crud     - Nettoyer ClientsCRUDHibernate"

# --- Lancer les applications ---
run-materialmvc:
	@echo ">> Lancement MaterialMVC (Gestion Location)..."
	cd "$(ROOT)$(MATERIAL_MVC)" && $(MVN) exec:java

run-hibernate-desktop:
	@echo ">> Lancement HibernateDesktopRepo (Order Management)..."
	cd "$(ROOT)$(HIBERNATE_DESKTOP)" && $(MVN) exec:java

run-clientscrud:
	@echo ">> Lancement ClientsCRUD..."
	cd "$(ROOT)$(CLIENTS_CRUD_ANT)" && $(MVN) compile exec:java

run-clients-crud:
	@echo ">> Lancement ClientsCRUDHibernate..."
	cd "$(ROOT)$(CLIENTS_CRUD)" && $(MVN) exec:java

# --- Compilation ---
build-materialmvc:
	@echo ">> Compilation MaterialMVC..."
	cd "$(ROOT)$(MATERIAL_MVC)" && $(MVN) compile

build-hibernate-desktop:
	@echo ">> Compilation HibernateDesktopRepo..."
	cd "$(ROOT)$(HIBERNATE_DESKTOP)" && $(MVN) compile

build-clientscrud:
	@echo ">> Compilation ClientsCRUD..."
	cd "$(ROOT)$(CLIENTS_CRUD_ANT)" && $(MVN) compile

build-clients-crud:
	@echo ">> Compilation ClientsCRUDHibernate..."
	cd "$(ROOT)$(CLIENTS_CRUD)" && $(MVN) compile

build-all: build-materialmvc build-hibernate-desktop build-clientscrud build-clients-crud
	@echo ">> Tous les projets sont compiles."

# --- Nettoyage ---
clean-materialmvc:
	@echo ">> Nettoyage MaterialMVC..."
	cd "$(ROOT)$(MATERIAL_MVC)" && $(MVN) clean

clean-hibernate-desktop:
	@echo ">> Nettoyage HibernateDesktopRepo..."
	cd "$(ROOT)$(HIBERNATE_DESKTOP)" && $(MVN) clean

clean-clientscrud:
	@echo ">> Nettoyage ClientsCRUD..."
	cd "$(ROOT)$(CLIENTS_CRUD_ANT)" && $(MVN) clean

clean-clients-crud:
	@echo ">> Nettoyage ClientsCRUDHibernate..."
	cd "$(ROOT)$(CLIENTS_CRUD)" && $(MVN) clean

clean-all: clean-materialmvc clean-hibernate-desktop clean-clientscrud clean-clients-crud
	@echo ">> Tous les projets sont nettoyes."

# Cibles courtes (alias)
run-m: run-materialmvc
run-h: run-hibernate-desktop
run-c: run-clients-crud
run-ca: run-clientscrud
