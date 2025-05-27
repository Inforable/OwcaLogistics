.PHONY: clean compile test run package

# Default target
all: compile

# Clean build artifacts
clean:
	mvn clean

# Compile the project
compile:
	mvn compile

# Run tests
test:
	mvn test

# Run the application
run:
	mvn javafx:run

# Package the application
package:
	mvn package

# Install dependencies
install:
	mvn install

# Generate documentation
docs:
	mvn javadoc:javadoc

# Create directories
init:
	mkdir -p data/shipments data/couriers data/parcels data/users data/settings
	mkdir -p courier_photos plugins output_reports customs_documents