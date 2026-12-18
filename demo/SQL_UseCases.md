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
    * When working with databases, writing SQL queries is only part of the job. You also need to understand how databases are strucutured and how the information inside them is managed. THis is where two important SQL concepts come in: Data Definition Lanuguage (DDL) and Data Manipulation Language (DML).
    * Although both are used when working with databases, they serve different purposes. DDL focuses on defining and changing the database structure, while DML deals with the data stored within that structure. Understanding the difference between them makes it easier to manage databases and write SQL queries effectively.
    * __What is DDL?__
        * Data Definition Language, commonly known as DDL, is a group of SQL commands used to create, modify, and remove database objects. These objects incldue tables, schemas, and other strcutures that organize information.
        * Think of a database table as a spreadsheet. Before entering infmraiton into it, you need to decide what columns it will contain, what type of data each column will accept, and how the information will be organized. DDL allows you to establish these rules.
        * Some of the most common DDL commands include:
            * __CREATE__: Creates a new database object, such as a table.
            * __ALTER__: Changes the strcuture of an existing object.
            * __DROP__: Removes a database object entirely.
            * __TRUNCATE__: Removes all rows from a table while keeping its structure.
    * __What is DML?__
        * Data Manipulation Language (DML) consists of SQL commands used to add, modify, and remove records within database tables. Unlike DDL, DML generally works with the information stored in a table rather than its strcuture.
        * Imagine that the employees table already exists. You now need to add employees, update their salaries, or remove records that are no longer needed. DML provides the commands to perform these operations.
        * Common DML commands include:
            * __INSERT__: Adds new records to a table.
            * __UPDATE__: Modifies existing records.
            * __DELETE__: Removes selected records from a table.
    * __Key Differences between DDL and DML__
        * The main difference is what each group of commands changes. DDL defines the database strcuture, while DML manages the records stored within it.
        * For instance, using ALTER TABLE to add a column changes the table's strcuture. Using UPDATE to change an employee's salary changes the data in an existing record. 
        * It is also worth noting that transaction behavior varies between database systems. Some DDL commands are committed automatically in certain systems, while others can participate in transactions. Therefore, it is important to understand how your particular database handles these operations.
    * __Conclusion__
        * DDL and DML are fundamental to working with SQL databases. DDL helps you build and maintain the structures tht hold information, while DML allows you to work with the information itself.
        * As you develop your SQL skills, understanding when to use each command will help you write clearer queries, manage data more safely, and work more confidently with relational databases. Whether you are building a database from scratch or analyzing existing business data, both concepts will remain essential.

* __Notes for Project__
    * To perform PostgreSQL in Ubuntu, we would need to perform the command of `sudo -i -u postgres psql`, it'll then ask for a password of the user of Ubuntu, in this case it'll ask for my standard login password for Ubuntu. Ensure that we have the tables created, copy and paste the create table commands into the Ubuntu terminal using the psql that is currently running in the terminal.