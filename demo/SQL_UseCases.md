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

* __Updated Use Cases for database (after completion)__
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
    * In scalable systems, one of the most underestimated decisions is choosing the right ID format. It seems like a small technical detail -- until your database starts to choke under the weight of bad indexing and fragmented inserts. 
    * UUIDv7 is part of the new UUID specification (RFC 9562), finalized in May 2023. It was created to bridge the gap between unordered UUIDs and performance-optimized identifiers. It's still a 128-bit UUID, just like UUIDv4, but with a smarter structure:
        * The first part encodes the current Unix timestamp in milliseconds.
        * The rest includes random bits for uniqueness.
        * The version is set to 7, clearly distinguishing it.
    * This means UUIDv7 identifiers are lexicographically sortable by time while still being globally unique.
    * UUIDv7 in action: Real Performance Gains:
        * I (The author of the article) ran a test inserting 100,000 rows into MySQL using different ID strategies. Here's what happened:
            * Auto-increment was lightning fast. As expected.
            * UUIDv4 was __painfully__ slow. Inserts were scattered, and range queries crawled.
            * ULID performed well -- ordered and fast.
            * UUIDv7 matched ULID in performance, while staying within the UUID ecosystem.
    * When to Use UUIDv7
        * Use UUIDv7 when your system needs:
            * Unique IDs that can be generated independently across services
            * Time-based sorting and efficient range queries
            * High insert performance without B+ Tree fragmentation
            * Compatibility with UUID-based fields, types, and libraries
        * You'll especially love UUIDv7 in systems like:
            * Event stores or activity feeds
            * Distributed databases
            * Logging and tracing systems
            * APIs that expose UUIDs externally
    * When Not to Use UUIDv7
        * There are a few cases where UUIDv7 may not be ideal:
            * You need __short, human-readable IDs__ for URLs or public-facing tokens
            * You're working in a very old or minimal environment without UUIDv7 support
            (though this is increasingly rare).

* __UUIDv7 versus SQL__
    * How UUIDv7 changes the Game
        1. Time-Ordered and Index-Friendly
            - UUIDv7 encodes a timestamp into its most significant bits. Every generated UUIDv7 is __monotonically increasing__ this means that it's bigger than the last one, following the chronology of creation. So when UUIDs are now used as primary keys of a table, and hence, indexed:
                * Inserts happen at the "end" of the index, not at a random place.
                * It's now possible to sort or paginate records by creation order, using just the ID -- no need for extra __created_at__ columns.
        1. Better Performance and Efficiency
            - PostgreSQL benchmarks have shown that switching from UUIDv4 to UUIDv7 yields a massive improvement on the database level when used as indexed key columns. We get both faster writes (less random I/O and fewer index updates), smaller indexes, faster range queries and lookups (thanks to sorting), and much more.
        1. Privacy and Compatibility Improvements
            - No MAC addresses or device info in the generated UUID (unlike UUIDv1), so privacy is preserved. UUIDv4 also no longer had this.
            - Globally unique and distributed-friendly, just like other UUIDs. So you can create them in your application before you save your entity to the database.
            - Enables __future-proofing__: makes sharding, merging, and scaling databases across regions easier. (Not that we have to, but we could.)

    * According to the Overview
        * UUIDv7 is generally the superior primary key choice for modern SQL databases like PostgreSQL and MySQL, though it requires special handling in Microsoft SQL Server. It also bridges the gap between traditional auto-incrementing integers (INT/BIGINT) and random UUIDs(UUIDv4) by combining a 48-bit Unix millisecond timestamp with random bits.

* __DDL vs SQL__
    * SQL commands are fundamental building blocks used to perform given operations on database. The operations include queries of data. Creating a table, adding data to tables, dropping the table, modifying the table and setting permissions for users. SQL Commands are mainly categorized into five categories:
        1. DDL - Data Definition Language
            * DDL consists of SQL commands that can be used for defining altering and deleting database structures such as tables, indexes and schemas. It simply deals with descriptions of the database schema and is used to create and modify the structure of database objects in the database.
        1. DQL - Data Query Language
            * DQL is used to fetch data from the database. The main command is SELECT, which retrieves records based on the query. The output is returned as a result set (a temporary table) that can be viewed or used in applications.
        1. DML - Data Manipulation Language
            * DML commands are used to manipulate the data stored in database tables. With DML, you insert new records, update existing ones, delete unwanted data or retrieve information.
        1. DCL - Data Control Language
            * DCL includes commands such as GRANT and REVOKE which mainly deal with the rights, permissions and other controls of the database system. These commands are used to control access to data in the database by granting or revoking permissions.
        1. TCL - Transaction Control Language
            * Transactions group a set of tasks into a single execution unit. Each transaction begins with a specific task and ends when all the tasks in the group are successfully completed. If any of the tasks fail, transaction fails. Therefore, a transaction has only two results: success or failure.
    * When working with databases, writing SQL queries is only part of the job. You also need to understand how databases are structured and how the information inside them is managed. This is where two important SQL concepts come in: Data Definition Language (DDL) and Data Manipulation Language (DML).
    * Although both are used when working with databases, they serve different purposes. DDL focuses on defining and changing the database structure, while DML deals with the data stored within that structure. Understanding the difference between them makes it easier to manage databases and write SQL queries effectively.
    * __What is DDL?__
        * Data Definition Language, commonly known as DDL, is a group of SQL commands used to create, modify, and remove database objects. These objects include tables, schemas, and other structures that organize information.
        * Think of a database table as a spreadsheet. Before entering information into it, you need to decide what columns it will contain, what type of data each column will accept, and how the information will be organized. DDL allows you to establish these rules.
        * Some of the most common DDL commands include:
            * __CREATE__: Creates a new database object, such as a table.
            * __ALTER__: Changes the structure of an existing object.
            * __DROP__: Removes a database object entirely.
            * __TRUNCATE__: Removes all rows from a table while keeping its structure.
    * __What is DML?__
        * Data Manipulation Language (DML) consists of SQL commands used to add, modify, and remove records within database tables. Unlike DDL, DML generally works with the information stored in a table rather than its structure.
        * Imagine that the employees table already exists. You now need to add employees, update their salaries, or remove records that are no longer needed. DML provides the commands to perform these operations.
        * Common DML commands include:
            * __INSERT__: Adds new records to a table.
            * __UPDATE__: Modifies existing records.
            * __DELETE__: Removes selected records from a table.
    * __Key Differences between DDL and DML__
        * The main difference is what each group of commands changes. DDL defines the database structure, while DML manages the records stored within it.
        * For instance, using ALTER TABLE to add a column changes the table's structure. Using UPDATE to change an employee's salary changes the data in an existing record. 
        * It is also worth noting that transaction behavior varies between database systems. Some DDL commands are committed automatically in certain systems, while others can participate in transactions. Therefore, it is important to understand how your particular database handles these operations.
    * __Conclusion__
        * DDL and DML are fundamental to working with SQL databases. DDL helps you build and maintain the structures that hold information, while DML allows you to work with the information itself.
        * As you develop your SQL skills, understanding when to use each command will help you write clearer queries, manage data more safely, and work more confidently with relational databases. Whether you are building a database from scratch or analyzing existing business data, both concepts will remain essential.
* __Annotations in Java__
    * Overview of Java Built-in Annotations (Baeldung.com)
        1. __Overview__
            * In this article, we'll talk about a core feature of the Java language - the default annotations available in the JDK
        1. __What an Annotation is__
            * Simply put, annotations are __Java types that are preceded by an "@" symbol.__
            * Java has had annotations ever since the 1.5 release. Since then, they've shaped the way we've designed our applications.
            * Spring and Hibernate are great examples of frameworks that rely heavily on annotations to enable various design techniques.
            * Basically, __an annotation assigns extra metadata to the source code it's bound to.__ By adding an annotation to a method, interface, class, or field, we can:
                1. Inform the compiler about warnings and errors
                1. Manipulate source code at compilation time
                1. Modify or examine behavior at runtime.
        1. __Java Built-in Annotations and subsections__
            * Now that we've reviewed the basics, let's take a look at some annotations that ship with core Java. First, there are several that inform compilation:
                1. *@Override*
                1. *@SuppressWarnings*
                1. *@Deprecated*
                1. *@SafeVarargs*
                1. *@FunctionalInterface*
                1. *@Native*
            * These annotations generate or suppress compiler warnings and errors. Applying them consistently is often a good practice since adding them can prevent future programmer error.
            * The __@Override__ annotation is used to indicate that a method overrides or replaces the behavior of an inherited method. __@SuppressWarnings__ indicates we want to ignore certain warnings from a part of the code. The __@SafeVarargs__ annotation also acts on a type of warning related to using varargs. The __@Deprecated__ annotation can abe used to mark an API as not intended for use anymore. Moreover, this annotation has been retrofitted in __Java 9__ to represent more information about the deprecation.
            * Java 8 allows us to write code in a more functional way. __Single Abstract Method interfaces__ are a big part of this. __If we intend a SAM interface to be used by lambdas, we can optionaly mark it as such with *@FunctionalInterface*__. Like *@Override* with methods, *@FunctionalInterface* declares our intentions with *Adder*. Now, whether we use *@FunctionalInterface* or not, we can still use *Adder* in the same way:

              ```java
              Adder adder = (a,b) -> a + b;
              int result = adder.add(4,5);
              ```

            * But if we add a second method to *Adder*, then the compiler will complain:

              ```java
              @FunctionalInterface
              public interface Adder{
                  //compiler complains that the interface is not a SAM

                  int add(int a, int b);
                  int div(int a, int b);
              }
              ```

                * Now, this would've compiled without the *FunctionalInterface* annotation. So, what does it give us?
            * Like, *@Override*, this annotation protects us against future programmer errors. __Even though it's legal to have more than one method on an interface, it isn't when that interface is being used as a lambda target__. Without this annotation, the compiler would break in the dozes of places where *Adder* was used as a lambda. Now, __it just breaks in *Adder* itself__.
        1. __Meta-Annotations and subsections__
            * Next, meta-annotations are annotations that can be applied to other annotations.
            * For example, these meta-annotations are used for annotation configuration:
                1. *@Target*
                1. *@Retention*
                1. *@Inherited*
                1. *@Documented*
                1. *@Repeatable*
            * __4.1 @Target__
                * The scope of annotations can vary based on the requirements. While one annotation is only used with methods, another annotation can be consumed with constructor and field declarations. __To determine the target elements of a custom annotation, we need to label it with a *@Target* annotation.__ *@Target* can work with __12 different element types.__ If we look at the source code of *@SafeVarargs*, then we can see that it must be only attached to constructors or methods:

                  ```java
                  @Documented
                  @Retention(RetentionPolicy.RUNTIME)
                  @Target({ElementType.CONSTRUCTOR, ElementType.METHOD})
                  public @interface SafeVarargs {

                  }
                  ```

            * __4.2 @Retention__
                * Some annotations are meant to be used as hints for the compiler, while others are used at runtime. __We use the *@Retention* annotation to say where in our program's lifecycle our annotation applies__. To do this, we need to configure *@Retention* with one of three retention polices:
                    1. *RetentionPolicy.SOURCE* -- visible by neither the compiler nor the runime
                    1. *RetentionPolicy.CLASS* -- visibile by the compiler
                    1. *RetentionPolicy.RUNTIME* -- visibile by the compiler and the runtime.
                * __If no *@Retention* annotation is present on the annotation declaration, then the retention policy defaults to the *RetentionPolicy.CLASS*.__
            * __4.3 *Inherited*__
                * In some siutations, we may need a subclass to have the annotations bound to a parent class. __We can use the *@Inherited* annotation propagate from an annotated class to its subclasses. If we apply *@Inherited* to our custome annotation and then apply it to *BaseClass*__:

                  ```java
                  @Inherited
                  @Target(ElementType.TYPE)
                  @Retention(RetentionPolicy.RUNTIME)
                  public @interface InheritedAnnotation {
                  }

                  @InheritedAnnotation
                  public class BaseClass {
                  }

                  public class DerivedClass extends BaseClass {
                  }
                  ```

                * Then, after extending the BaseClass, we should see that *DerivedClass* appears to ahve the same annotation at runtime:

                  ```java
                  @Test
                  public void whenAnnotationInherited_thenShouldExist() {
                      DerivedClass derivedClass = new DerivedClass();
                      InheritedAnnotation annotation = derivedClass.getClass()
                      .getAnnotation(InheritedAnnotation.class);

                      assertThat(annotation, instanceOf(InheritedAnnotation.class));
                  }
                  ```

                * __Without the *@Inherited* annotation, the above test would fail__
            * __4.4 *@Documented*__
                * By default, Java doesn't document the usage of annotations in Javadocs. __But we can use the *@Documented* annotation to change Java's default behavior.__ If we create annotation that uses *@Documented*:

                  ```java
                  @Documented
                  @Target(ElementType.FIELD)
                  @Retention(RetentionPolicy.RUNTIME)
                  public @interface ExcelCell {
                      int value();
                  }
                  ```

                * And, apply it to the appropriate Java element:

                  ```java
                  public class Employee {
                      @ExcelCell(0)
                      public String name;
                  }
                  ```

* __Reflection in Java (Geeks for Geeks)__
    * Reflection in Java allows a program to inspect and manipulate classes, methods, fields, and constructors at runtime, even when their details are unknown at compile time. It is provided through the java.lang.reflect package and is widely used in frameworks and libraries.
        * To examine class metadata (methods, fields, constructors) during runtime
        * To create objects and invoke methods dynamically
        * To access and modify fields or methods whose names are determined at runtime
        * To build flexible, extensible frameworks that work with unknown classes.
    * __Java Reflection API__
        * Java provides reflection thorugh the following key classes:
            * Class
            * Constructor
            * Method
            * Field
        * These classes are located in the java.long and java.lang.reflect packages.
        1. __Getting Class Object in Java__
            * Before performing any reflection operation, a Class object must be obtained. The Class object represents the runtime metadata of a class, such as its methods, fields, and constructors.
            * Ways to Get Class Object:

              ```java
              Class<?> c1 = Test.class;
              Class<?> c2 = Class.forName("Test");

              Test obj = new Test();
              Class<?> c3 = obj.getClass();
              ```

        1. __Creating Objects Using Reflection__
            * Reflection allows objects to be created dynamically at runtime without using the new keyword. This is done by retrieving a Constructor object and invoking it programmatically.
            
              ```java
              import java.lang.reflect.Constructor;

              class Test {
                  public Test() {
                      System.out.println("Object Created");
                  }
              }

              public class GFG {
                  public static void main(String[] args) throws Exception {
                      Constructor<Test> constructor = Test.class.getConstructor();
                      constructor.newInstance();
                  }
              }
              ```
            
        1. __Accessing Methods using Reflection__
            * Using reflection, methods of a class can be discovered and invoked at runitme by their names. This is useful when method detials are not known at compile time. 

              ```java
              import java.lang.reflect.Method;

              class Test {
                  public void show() {
                      System.out.println("Method Invoked");
                  }
              }

              public class GFG {
                  public static void main(String[] args) throws Exception {
                      Test obj = new Test();
                      Method m = Test.class.getMethod("show");
                      m.invoke(obj);
                  }
              }
              ```

        1. __Accessing Fields Using Reflection__
            * Reflection provides the ability to access and modify class fields dynamically, including private fields. This is achieved using the Field class and can bypass access restrictions if required.

              ```java
              import java.lang.reflect.Field;

              class Test {
                  private String msg = "Hello";
              }

              public class GFG {
                  public static void main(String[] args) throws Exception {
                      Test obj = new Test();
                      Field f = Test.class.getDeclaredField("msg");
                      f.setAccessible(true);
                      System.out.println(f.get(obj));
                  }
              }
              ```

    * Reflection vs Normal Code

      | Feature | Reflection | Normal Code |
      | --- | --- | --- |
      | Compile-time Safety | No | Yes |
      | Performance | Slower | Faster |
      | Performance | High | Low |
      | Security | Lower | Higher |

* __Java Annotations vs. Python Decorators: A Comparative Guide (Medium article)__
    * Annotations in Java and decorators in Python serve as powerful tools that enable developers to extend and modify functionality in their programs without alterning the core logic. Although they have distinct implementations and underlying philosophies, both annotations and decorators provide mechanisms for metadata and behavioral enhancements. In this article, we'll explore the concepts, use cases, and differences between Java annotations and Python decorators, highlighting how each adds flexibility and expressiveness to the respective language.
    * __What are Java Annotations?__
        * Java annotations are metadata tags added to Java code elements, such as classes, methods, fields, or parameters, to provide additional information that can influence program behavior at compile-time or runtime. Annotations are non-intrusive, meaning they don't change the logic of the code but instead serve as cues or markers for the compiler, IDE, or runtime.
        * __Common examples of Java annotations include__:
            * __@Override__ - Indicates that a method overrides a superclass method.
            * __@Deprecated__ - Markes code as outdated and singals that it may be removed in future versions
            * __@SuppressWarnings__ - Instructs the compiler to ignore specifc warnings.
        * Annotations are processed using frameworks or libraries, such as Spring or JPA, that can scan for annotations and apply relevant configurations.
    * __Key Features of Java Annotations:__
        * __Metadata-Driven:__ Java annotations are primarily used to add metadata, making it easier to read and interpret code without directly modifying the program's logic.
        * __Compile-Time and Runtime Availability:__ Java allows annotations to be processed at compile-time, through reflection, or by specialized tools at runtime.
        * __Static and Declarative:__ Annotations in Java static - they are applied directly to elements in the code and are typically declarative, meaning they instruct or describe behavior but don't implement it.

    * __What are Python Decorators?__
        * Python decorators are functions or classes that modify the behavior of other functions or classes. Unlike Java annotations, decorators are dynamic and executable at runtime (meaning that they're just regular Python code that runs while your program is executing, rather than permanent rules locked in before the program starts). By using the __@decorator_name__ syntax, decorators wrap around functions or methods to enchance or alter their behavior. This makes them particular useful for implementing cross-cutting concerns like logging, access control, or caching.
        * Some popular decorators in Python include:
            * __@staticmethod__ - Converts a method to a static method.
            * __@classmethod__ - Converts a method to a class method.
            * __@property__ - Turns a method into a read-only attribute.
            * __@functools.lru_cache__ - Provides caching for functions to optimize performance
    * __Key Features of Python Decorators__
        * __Behavioral Modification__: Python decorators can directly modify the behavior of functions, methods, and classes, adding dynamic behavior without changing the core function logic. 
        * __Higher-Order Functions__: Decorators leverage Python's ability to treat functions as first-class objects, meaning they can accept functions as arguments or return them.
        * __Composable and Flexible__: Multiple decorators can be applied to a single function, allowing for higher modular and reusable code. 
    * __Comparing Java Annotations and Pythong Decorators__
        * Though they appear similar in syntax (__@annotation__ in Java and __@decorator__ in Python), Java annotations and Python decorators differ significantly in function and flexibility.

          | Feature | Java Annotations | Python Decorators |
          | --- | --- | --- |
          | __Purpose__ | Provide metadata and instruct compilers/tools | Modify function/class behavior at runtime |
          | __Static vs Dynamic__ | Primarily Static, often compile-time or runtime metadata | Dynamic, apply changes to function or class behavior |
          | __Common Use Cases__ | Framework configurations, dependency injection, validation | Logging, authentication, access controle, caching |
          | __Syntax and Structure__ | Defined with __@interface__, metadata-only | Defined as funcitons/classes, modifies behavior |
          | __Applicability__ | Classes, fields, methods, parameters | Functions, methods, classes |
          | __Execution Context__ | Compile-time or runtime (reflection) | Runtime-only |
          | __Impact on Code Logic__ | Metadata only, doesn't alter logic | Directly modifies behavior |

* __Notes for Project__
    * To perform PostgreSQL in Ubuntu, we would need to perform the command of `sudo -i -u postgres psql`, it'll then ask for a password of the user of Ubuntu, in this case it'll ask for my standard login password for Ubuntu. Ensure that we have the tables created, copy and paste the create table commands into the Ubuntu terminal using the psql that is currently running in the terminal.