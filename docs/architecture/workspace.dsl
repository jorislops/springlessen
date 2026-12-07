workspace "Les 1 - Authors and Messages" "C4 views of the authors and messages API." {
    model {
        user = person "API user" "Uses an HTTP client to manage authors and messages."

        les1 = softwareSystem "Authors and Messages" "Provides an API for managing authors and their messages." {
            api = container "API application" "Serves the REST API and implements the application logic." "Java, Spring Boot" {
                group "Controllers and error handling" {
                    authorController = component "AuthorController" "Handles /api/authors requests and validates request DTOs." "Spring MVC"
                    messageController = component "MessageController" "Handles /api/messages requests and validates request DTOs." "Spring MVC"
                    exceptionHandler = component "ValidationExceptionHandler" "Turns validation, missing resource and password mismatch errors into Problem Details responses." "Spring MVC"
                }
                group "Services" {
                    authorService = component "AuthorService" "Manages authors and checks password confirmation." "Spring service"
                    messageService = component "MessageService" "Manages messages and looks up their authors." "Spring service"
                }
                authorMapper = component "AuthorMapper" "Maps author request and response DTOs and updates author entities." "MapStruct"
                messageMapper = component "MessageMapper" "Maps message entities to response DTOs." "MapStruct"
                group "Repositories" {
                    authorRepository = component "AuthorRepository" "Reads and writes authors, including queries that fetch their messages." "Spring Data JPA"
                    messageRepository = component "MessageRepository" "Reads and writes messages." "Spring Data JPA"
                }
                dataSeeder = component "DataSeeder" "Creates example authors and messages at startup when the dev profile is active." "CommandLineRunner, Datafaker" "Development"
            }

            database = container "Database" "Stores authors and messages. The dev profile configures a local PostgreSQL database." "PostgreSQL" "Database"
        }

        user -> les1 "Manages authors and messages using the API"
        user -> api "Sends API requests and receives responses" "HTTP/JSON"
        api -> database "Reads and writes authors and messages" "JPA/JDBC"

        user -> authorController "Manages authors" "HTTP/JSON"
        user -> messageController "Manages messages" "HTTP/JSON"
        authorController -> authorService "Delegates author operations"
        authorController -> authorMapper "Maps request DTOs to author entities"
        messageController -> messageService "Delegates message operations"
        authorController -> exceptionHandler "Errors are handled by"
        messageController -> exceptionHandler "Errors are handled by"
        authorService -> authorMapper "Maps author responses and updates author entities"
        authorService -> authorRepository "Reads and writes authors"
        messageService -> messageMapper "Maps message response DTOs"
        messageService -> authorRepository "Looks up the author when creating a message"
        messageService -> messageRepository "Reads and writes messages"
        dataSeeder -> authorRepository "Creates example authors"
        dataSeeder -> messageRepository "Creates example messages"
        authorRepository -> database "Reads and writes authors" "JPA/JDBC"
        messageRepository -> database "Reads and writes messages" "JPA/JDBC"
    }

    views {
        systemContext les1 "SystemContext" {
            title "System context - Authors and Messages"
            include *
            autoLayout lr
        }

        container les1 "Containers" {
            title "Containers - Authors and Messages"
            include *
            autoLayout lr
        }

        component api "Components" {
            title "Components - API application"
            description "The active request paths use Spring Data JPA. The separate MessageInMemoryRepository bean is not used by MessageService."
            include *
            autoLayout lr
        }

        dynamic api "CreateMessage" {
            title "Creating a message"
            description "The message service checks that the author exists before saving the message."
            user -> messageController "POST /api/messages with text and authorId"
            messageController -> messageService "Create message"
            messageService -> authorRepository "Find author by ID"
            authorRepository -> database "Read author"
            messageService -> messageRepository "Save message with author"
            messageRepository -> database "Write message"
            autoLayout lr
        }

        styles {
            element "Person" {
                shape person
                background #08427b
                color #ffffff
            }
            element "Software System" {
                background #1168bd
                color #ffffff
            }
            element "Container" {
                background #438dd5
                color #ffffff
            }
            element "Component" {
                background #85bbf0
                color #000000
            }
            element "Database" {
                shape cylinder
            }
            element "Development" {
                background #dddddd
                color #000000
            }
        }
    }
}
