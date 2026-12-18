# ─────────────────────────────────────────────
#  ERPlatform — Makefile
# ─────────────────────────────────────────────

# Directories
SRC_DIR   := erp
OUT_DIR   := obj
LIB       := po-uilib.jar

# Java tools
JAVAC     := javac
JAVA      := java

# Main class
MAIN      := erp.app.App

# Classpath (compiled output + library)
CP        := $(OUT_DIR):$(LIB)

# All .java source files (recursive)
SOURCES   := $(shell find $(SRC_DIR) -name "*.java")

# ─────────────────────────────────────────────

.PHONY: all compile run clean

## all: compile and run (default target)
all: compile run

## compile: compile all Java sources into obj/
compile:
	@echo "🔨 Compiling sources..."
	@mkdir -p $(OUT_DIR)
	$(JAVAC) -cp $(LIB) -d $(OUT_DIR) $(SOURCES)
	@echo "✅ Compilation successful."

## run: run the application
run:
	@echo "🚀 Running ERPlatform..."
	$(JAVA) -cp $(CP) $(MAIN)

## clean: remove all compiled class files
clean:
	@echo "🧹 Cleaning compiled output..."
	@rm -rf $(OUT_DIR)/erp
	@echo "✅ Clean done."
