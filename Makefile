.PHONY: run build test clean

# Run the application
run:
	./gradlew run

# Build the project
build:
	./gradlew build

# Run all tests
test:
	./gradlew test

# Clean build artifacts
clean:
	./gradlew clean
