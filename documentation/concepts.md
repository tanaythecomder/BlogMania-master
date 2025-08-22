# Why Modules

# Overview
Java has packages in it, so it will solve all problems right ??? 

Well yes, it will kind of solve all the problems but what if your project is big and it has many different independent domains in it.
The problem then with packages will be that the code will be complicated as the package creation will be done as per the domain it is trying to server, not as per the content it actually has

## Understanding what is domain
In business driven applications ( which spring is usually used for ), there are many different things that are to be created for different business domains.

You can think of domain as a department, like in a business there will be a sales department, finance department etc. Similarly in code as well we need to create these departments.

So in java project or any other project for any other programming language we can create these departments using modules.

## The common module
The common module is a dependency for all the other modules in the project, but it is not dependent on any of them.

This module will usually have the following stuff in it
1. Those services which are reusable or you cannot place them in any other module
2. Any of the dtos which are shared will be placed in the common module

---

# Why Unit tests

## What is a unit 

In java, there are nothing as functions, rather there are methods in java. Java is purely object oriented and thus the smallest unit of anything you can create in java is a class. 

So in our notation, when we are saying that we are trying to create a unit test, then what we mean is that we are trying to create test for a class ( which is a unit of java ).

## The problem
You have written a class, the class as some methods that perform some action, now the codebase in which your class resides, many different developers are working over it, so you would want to ensure a guarantee that if someone is introducing a change in the code base, he or she should not accidently change what your class is intending to do.

Thus tests are necessary in which you write that this class must behave in this way and if it is not behaving then fail the test.

So each time when you try to push code to remote, the tests will run and if they fail, then the developer has changed the logic or the work that your class was performing.

If this was not a desired change, then we can catch the bug before it was released.

In case if it was a required change in your class, the developer will also update the tests for the same.


---




