* __Use Cases for Database__
    * Add a gift
        * Account id
        * Gift name
        * URL for Gift
        * Amount requested for specified gift
        * Total value of gift
        * Generated ID number
        * Color of gift
        * Gift Size
    * Delete Gift
        * Gift Id
    * Edit gift
        * Edit everything in the table, minus recipient and id number
    * Get list for self
        * Recipient
    * Get list for Recipient
        * Recipient
    * Create account
        * Email
        * Password
        * Name
        * Account Id
        * Username

* __Updated Uses cases for database (after completion)__
    *  User Account
        * Account Id
        * User account
        * User Password
        * Username
    * Gift Recipient
        * Recipient Id
        * Account Id
        *  Recipient Name
    * Gift
        * Gift id
        * Account id
        * Recipient id
        * Gift Name
        * Gift URL
        * Request Gift amount
        * Cost of gift
        * Gift Color
        * Gift Size

* __What is UUIDv7?__
    * In scalable systems, one of the most underestimated decisions is choosing the right ID format. IT seems like a small technical detail -- until your database starts to choke under the weight of bad indexing and fragmented inserts. 
    * UUIDv7 is part of the new UUID specification (RFC 9562), finalized in May 2023. It was created to bridge the gap between unordered UUIDs and performance-optimized identifiers. It's still a 128-bit UUID, just like UUIDv4, but with a smarter structure:
        * The first part encodes the current Unix timestamp in milliseconds.
        * The rest includes random bits for uniqueness.
        * The version is set to 7, clearly distinguishing it.
    * This means UUIDv7 identifiers are lexicographically sortable by time while still being globally unique.
    * UUIDv7 in action: Real Performance Gains:
        * I (The author of the article) ran a test inserting 100,00 rows into MySQL using different ID strategies. Here's waht happened:
            * Auto-increment was lightning fast. As expected.
            * UUIDv4 was __painfully__ slow. Inserts were scattered, and range queries crawled.
            * ULID performed well -- ordered and fast.
            * UUIDv7 matched ULID in performance, while staying within the UUID ecosystem.
    * When to Use UUIDv7
        * Use UUIDv7 when your system needs:
            * Unique IDs that can be generated independently across services
            * Time-based sorting and efficient range queries
            * High insert performance without B+ Tree fragmentation
            * Compatibility with UUId-based fields, types, and libraries
        * You'll especially love UUIDv7 in systems like:
            * Event stores or activity feeds
            * Distributed databases
            * Logging and tracing systems
            * APIs that expoxe UUIDs externally
    * When Not to Use UUIDv7
        * There are a few cases where UUIDv7 may not be ideal:
            * You need __short, human-readable IDs__ for URLs or public-facing tokens
            * You're working in a very old or minimal environment without UUIDv7 support
            (though this is increasingly rare).

* __UUIDv7 versus SQL__
    * How UUIDv7 changes the Game
        1. Time-Ordered and Index and Index-Friendly
            - UUIDv7 encodes a timesatmp into its most significant bits. Every generated UUIDv7 is __monotonically increasing__ this means that it's bigger than the last one, following the chronology of creation. So when UUIds are now used as primary keys of a table, and hence, indexed:
                * Inserts happen at the "end" of the index, not at a random place.
                * It's now possible to sort or paginate records by creation order, using just the ID -- no need for extra __created_at__ columns.
        1. Better Performance and Efficiency
            - PostgreSQL benchmarks have shown that switching from UUIDv4 to UUIDv7 yields a massive improvement on the database level when used as indexed key columns. We get both faster writes (less random I/O and fewer index updates), smaller indexes, faster range queries and lookups (thanks to sorting), and much more.
        1. Privacy and Compatibility Improvements
            - No MAC addresses or device info in the generated UUID (unlike UUIDv1), so privacy is preserved. UUIDv4 also no longer had this.
            - Globally unique and distributed-friendly, just like other UUIDs. So you can create them in your application before you save your entity to hte database.
            - Enables __future-proofing__: makes sharding, merging, and scaling databases across regions easier. (Not that we have to, but we could.)

    * According to the Overview
        * UUIDv7 is generally the superior primary key choice for modern SQL databases like PostgreSQL and MySQL, though it requres special handling in Microsoft SQL Server. It also bridges the gap between traditional auto-incrementing integers (INT/BIGINT) and random UUIDs(UUIDv4) by combining a 48-bit Unix millisecond timestamp with random bits.

* __DDL vs SQL__
    * SQL commands are fundamental building blocks used to perform given operations on database. The operations incldue queries of daata. Creating a table, adding data to tables, dropping the table, modifying the table and setting permssions for users. SQL Commands are mainly categorized into five categories:
        1. DDL - Data Definition Language
            * DDL consists of SQL commands that can be used for defining altering and deleting database structures such as tables, indexes and schemas. It simply deals with descriptions of the database schema and is used to create and modify the strucutre of database objects in the database.
    1. DQL - Data Query Language
        * DQL is used to fetch data from the database. The main command is SELECT, which retrieves records based on the query. The output is returned as a result set (a temporary table) that can be viewed or used in applications.
    1. DML - Data Manipulation Language
        * DML commands are used to manipulate the data stored in database tables. With DML, you insert new records, update existing ones, delete unwated data or retrieve information.
    1. DCL - Data Control Language
        * DCL includes commands such as GRANT and REVOKE which mainly deal with the rights, permissions and other controls of the database system. These commands are used to control access to data in the database by granting or revoking permissions.
    1. TCL - Transaction Control Language
        * Transactions group a set of tasks into a single execution unit. Each transaction begins with a specific task and ends when all the tasks in the group are successfully completed. If any of the tasks fail, transaction fails. Therefore, a transaction has only two results: success or failure.