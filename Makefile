
JAVAC = javac
JAVA = java
SRC_DIR = src
CLASS_DIR = class
LIB = lib/ojdbc6.jar
CLASSPATH = .:$(LIB):$(CLASS_DIR)

SOURCES = $(wildcard $(SRC_DIR)/*.java)

all: $(CLASS_DIR) compile

$(CLASS_DIR):
	mkdir -p $(CLASS_DIR)

compile:
	$(JAVAC) -cp $(CLASSPATH) -d $(CLASS_DIR) $(SOURCES)

run:
	$(JAVA) -cp $(CLASSPATH) Test

clean:
	rm -rf $(CLASS_DIR)/*.class

.PHONY: all compile run clean