#include <iostream>
#include <cassert>
#include "main1.cpp"  // Assuming TypeInfo class is in "TypeInfo.h"

using namespace std;


void testTypeAliasResolver() {
    TypeAliasResolver resolver;
    resolver.defineAlias("Str", "string");
    resolver.defineAlias("Num", "int");

    assert(resolver.resolveType("Str") == "string");
    assert(resolver.resolveType("Num") == "int");
    assert(resolver.resolveType("float") == "float");  // No alias, should return same type

    cout << "✅ testTypeAliasResolver passed!" << endl;
}

void testTypeInference() {
    TypeInference inference;
    inference.defineAlias("Str", "string");
    inference.defineAlias("Num", "int");

    ASTNode userType("User");
    userType.addMember("id", "Num");
    userType.addMember("name", "Str");
    userType.addMethod("getProfile", "string");

    inference.infer(userType);

    inference.printInferredTypes();  // Should contain User with correct type resolution

    cout << "✅ testTypeInference passed!" << endl;
}

void testCycleDetection() {
    TypeGraph graph;
    graph.addEdge("A", "B");
    graph.addEdge("B", "C");
    graph.addEdge("C", "A"); // Creates a cycle

    graph.detectCycles();
    assert(!graph.getCycleWarnings().empty());

    cout << "✅ testCycleDetection passed!" << endl;
}

void testTypeConstraintChecker() {
    TypeConstraintChecker checker;
    ASTNode linkedList("LinkedList<T>");
    linkedList.addMember("head", "string"); // Should trigger a violation

    checker.checkConstraints(linkedList);
    checker.printViolations(); // Expected output: Constraint violation message

    cout << "✅ testTypeConstraintChecker passed!" << endl;
}

void testTypeOptimizer() {
    TypeOptimizer optimizer;
    optimizer.autoConvertTypes("int", "float"); // Valid conversion
    optimizer.autoConvertTypes("float", "double"); // Valid conversion
    optimizer.autoConvertTypes("int", "string"); // Invalid conversion, should not be optimized

    optimizer.printOptimizations();  // Expected output: Two optimization messages

    cout << "✅ testTypeOptimizer passed!" << endl;
}

void testTypeSystemManager() {
    TypeSystemManager manager;
    manager.run(); // Should execute without errors

    cout << "✅ testTypeSystemManager passed!" << endl;
}

int main() {
    testTypeAliasResolver();
    testTypeInference();
    testCycleDetection();
    testTypeConstraintChecker();
    testTypeOptimizer();
    testTypeSystemManager();

    cout << "🎉 All tests passed successfully!" << endl;
    return 0;
}


// void test_defineAlias() {
//     TypeInference inference;
//     inference.defineAlias("Str", "string");
//     inference.defineAlias("Num", "int");

//     TypeAliasResolver resolver;
//     resolver.defineAlias("Str", "string");
//     resolver.defineAlias("Num", "int");

//     assert(resolver.resolveType("Str") == "string");
//     assert(resolver.resolveType("Num") == "int");
//     assert(resolver.resolveType("float") == "float");

//     cout << "✅ test_defineAlias passed!" << endl;
// }

// void test_infer() {
//     TypeInference inference;
//     inference.defineAlias("Str", "string");
//     inference.defineAlias("Num", "int");

//     ASTNode userType("User");
//     userType.addMember("id", "Num");
//     userType.addMember("name", "Str");
//     userType.addMethod("getProfile", "string");

//     inference.infer(userType);

//     cout << "✅ test_infer passed!" << endl;
// }

// void test_analyzeErrors() {
//     TypeInference inference;

//     ASTNode cyclicTypeA("ClassA");
//     ASTNode cyclicTypeB("ClassB");
//     cyclicTypeA.addSuperType("ClassB");
//     cyclicTypeB.addSuperType("ClassA");

//     inference.infer(cyclicTypeA);
//     inference.infer(cyclicTypeB);

//     inference.analyzeErrors();  // Should detect a cycle

//     cout << "✅ test_analyzeErrors passed!" << endl;
// }

// void test_printInferredTypes() {
//     TypeInference inference;
//     inference.defineAlias("Str", "string");
//     inference.defineAlias("Num", "int");

//     ASTNode userType("User");
//     userType.addMember("id", "Num");
//     userType.addMember("name", "Str");

//     inference.infer(userType);
//     inference.printInferredTypes();  // Should print inferred types

//     cout << "✅ test_printInferredTypes passed!" << endl;
// }

// int main() {
//     test_defineAlias();
//     test_infer();
//     test_analyzeErrors();
//     test_printInferredTypes();

//     cout << "✅ All tests passed!" << endl;
//     return 0;
// }


// void testAutoConvertTypes() {
//     TypeOptimizer optimizer;

//     // Valid conversions
//     optimizer.autoConvertTypes("int", "float");
//     optimizer.autoConvertTypes("float", "double");

//     // Invalid conversion (should not be added)
//     optimizer.autoConvertTypes("int", "string");

//     // Capture output
//     cout << "Running testAutoConvertTypes..." << endl;
//     optimizer.printOptimizations();
// }

// void testNoOptimizationForInvalidConversion() {
//     TypeOptimizer optimizer;

//     optimizer.autoConvertTypes("string", "int");  // Invalid conversion
//     optimizer.autoConvertTypes("double", "int");  // Invalid conversion

//     // Should print nothing
//     cout << "Running testNoOptimizationForInvalidConversion..." << endl;
//     optimizer.printOptimizations();
// }

// void testMultipleConversions() {
//     TypeOptimizer optimizer;

//     optimizer.autoConvertTypes("int", "float");
//     optimizer.autoConvertTypes("int", "double");  // Not a direct valid conversion
//     optimizer.autoConvertTypes("float", "double");

//     cout << "Running testMultipleConversions..." << endl;
//     optimizer.printOptimizations();
// }

// int main() {
//     testAutoConvertTypes();
//     testNoOptimizationForInvalidConversion();
//     testMultipleConversions();

//     cout << "All tests passed successfully!" << endl;
//     return 0;
// }


// void test_no_violation() {
//     TypeConstraintChecker checker;
//     ASTNode validNode("ValidNode");
//     validNode.addMember("data", "Number");

//     checker.checkConstraints(validNode);

//     cout << "Test No Violation: Passed ✅" << endl;
// }

// void test_violation_linkedlist() {
//     TypeConstraintChecker checker;
//     ASTNode linkedListNode("LinkedList<T>");
//     linkedListNode.addMember("head", "String"); // Should trigger a constraint violation

//     checker.checkConstraints(linkedListNode);

//     cout << "Test Violation LinkedList: Passed ✅" << endl;
// }

// void test_multiple_constraints() {
//     TypeConstraintChecker checker;
//     ASTNode linkedListNode("LinkedList<T>");
//     linkedListNode.addMember("head", "String"); // Should trigger a violation

//     ASTNode anotherNode("Another<T>");
//     anotherNode.addMember("value", "Char"); // No violation expected

//     checker.checkConstraints(linkedListNode);
//     checker.checkConstraints(anotherNode);

//     cout << "Test Multiple Constraints: Passed ✅" << endl;
// }

// void test_violation_output() {
//     TypeConstraintChecker checker;
//     ASTNode linkedListNode("LinkedList<T>");
//     linkedListNode.addMember("head", "Boolean"); // Should trigger a constraint violation

//     checker.checkConstraints(linkedListNode);
//     checker.printViolations(); // Should print a JSON-like message

//     cout << "Test Violation Output: Passed ✅" << endl;
// }

// int main() {
//     test_no_violation();
//     test_violation_linkedlist();
//     test_multiple_constraints();
//     test_violation_output();

//     cout << "All test cases passed successfully! 🎉" << endl;
//     return 0;
// }



// void test_defineAlias() {
//     TypeAliasResolver resolver;
//     resolver.defineAlias("IntAlias", "int");
//     resolver.defineAlias("FloatAlias", "float");

//     // Check if alias mapping is correct
//     assert(resolver.resolveType("IntAlias") == "int");
//     assert(resolver.resolveType("FloatAlias") == "float");

//     cout << "test_defineAlias passed!" << endl;
// }

// void test_resolveType_existingAlias() {
//     TypeAliasResolver resolver;
//     resolver.defineAlias("MyString", "string");
    
//     // Resolving existing alias
//     assert(resolver.resolveType("MyString") == "string");

//     cout << "test_resolveType_existingAlias passed!" << endl;
// }

// void test_resolveType_nonExistingAlias() {
//     TypeAliasResolver resolver;
    
//     // Resolving a type that has no alias should return the same type
//     assert(resolver.resolveType("SomeType") == "SomeType");

//     cout << "test_resolveType_nonExistingAlias passed!" << endl;
// }

// void test_multipleAliases() {
//     TypeAliasResolver resolver;
//     resolver.defineAlias("AliasA", "int");
//     resolver.defineAlias("AliasB", "AliasA");  // Chained alias

//     // It should not resolve recursively, only direct mapping is tested
//     assert(resolver.resolveType("AliasA") == "int");
//     assert(resolver.resolveType("AliasB") == "AliasA");  // Not recursively resolved

//     cout << "test_multipleAliases passed!" << endl;
// }

// void test_overrideAlias() {
//     TypeAliasResolver resolver;
//     resolver.defineAlias("OldAlias", "int");
//     resolver.defineAlias("OldAlias", "float");  // Overriding existing alias

//     assert(resolver.resolveType("OldAlias") == "float");  // Should return the updated type

//     cout << "test_overrideAlias passed!" << endl;
// }

// int main() {
//     test_defineAlias();
//     test_resolveType_existingAlias();
//     test_resolveType_nonExistingAlias();
//     test_multipleAliases();
//     test_overrideAlias();

//     cout << "All TypeAliasResolver tests passed!" << endl;
//     return 0;
// }


// void testAddEdge() {
//     TypeGraph graph;
//     graph.addEdge("A", "B");
//     graph.addEdge("B", "C");
//     graph.addEdge("C", "D");

//     cout << "Test Add Edge: PASSED" << endl;
// }

// void testDetectCycle_NoCycle() {
//     TypeGraph graph;
//     graph.addEdge("A", "B");
//     graph.addEdge("B", "C");
//     graph.addEdge("C", "D");

//     graph.detectCycles();
//     assert(graph.getCycleWarnings().empty());

//     cout << "Test Detect Cycle (No Cycle): PASSED" << endl;
// }

// void testDetectCycle_WithCycle() {
//     TypeGraph graph;
//     graph.addEdge("A", "B");
//     graph.addEdge("B", "C");
//     graph.addEdge("C", "A"); // Cycle: A → B → C → A

//     graph.detectCycles();
//     assert(!graph.getCycleWarnings().empty());
//     assert(graph.getCycleWarnings()[0] == "Higher-order cycle detected in A" ||
//            graph.getCycleWarnings()[0] == "Higher-order cycle detected in B" ||
//            graph.getCycleWarnings()[0] == "Higher-order cycle detected in C");

//     cout << "Test Detect Cycle (With Cycle): PASSED" << endl;
// }

// void testPrintWarnings() {
//     TypeGraph graph;
//     graph.addEdge("X", "Y");
//     graph.addEdge("Y", "X"); // Cycle

//     graph.detectCycles();
//     graph.printWarnings(); // Should print warning message

//     cout << "Test Print Warnings: PASSED" << endl;
// }

// int main() {
//     testAddEdge();
//     testDetectCycle_NoCycle();
//     testDetectCycle_WithCycle();
//     testPrintWarnings();

//     cout << "All TypeGraph tests passed!" << endl;
//     return 0;
// }



// void testASTNodeCreation() {
//     ASTNode node("TestNode");
//     assert(node.name == "TestNode");
//     assert(node.generics.empty());
//     assert(node.members.empty());
//     assert(node.methods.empty());
//     assert(node.superType.empty());
//     assert(node.dependencies.empty());
//     cout << "✅ testASTNodeCreation passed!" << endl;
// }

// void testAddGeneric() {
//     ASTNode node("GenericNode");
//     node.addGeneric("T");
//     assert(node.generics.size() == 1);
//     assert(node.generics[0] == "T");
//     cout << "✅ testAddGeneric passed!" << endl;
// }

// void testAddSuperType() {
//     ASTNode node("ChildNode");
//     node.addSuperType("ParentNode");
//     assert(node.superType == "ParentNode");
//     cout << "✅ testAddSuperType passed!" << endl;
// }

// void testAddMember() {
//     ASTNode node("MemberNode");
//     node.addMember("id", "int");
//     node.addMember("name", "string");

//     assert(node.members.size() == 2);
//     assert(node.members["id"] == "int");
//     assert(node.members["name"] == "string");
//     cout << "✅ testAddMember passed!" << endl;
// }

// void testAddMethod() {
//     ASTNode node("MethodNode");
//     node.addMethod("getName", "string");
//     node.addMethod("getId", "int");

//     assert(node.methods.size() == 2);
//     assert(node.methods[0] == "getName -> string");
//     assert(node.methods[1] == "getId -> int");
//     cout << "✅ testAddMethod passed!" << endl;
// }

// void testAddDependency() {
//     ASTNode node("DependencyNode");
//     node.addDependency("DatabaseModule");
//     node.addDependency("NetworkingModule");

//     assert(node.dependencies.size() == 2);
//     assert(node.dependencies[0] == "DatabaseModule");
//     assert(node.dependencies[1] == "NetworkingModule");
//     cout << "✅ testAddDependency passed!" << endl;
// }

// int main() {
//     testASTNodeCreation();
//     testAddGeneric();
//     testAddSuperType();
//     testAddMember();
//     testAddMethod();
//     testAddDependency();

//     cout << "🎉 All ASTNode tests passed successfully!" << endl;
//     return 0;
// }



// void testTypeInfoDefaultConstructor() {
//     TypeInfo t;
//     assert(t.typeName.empty());
//     assert(t.superType.empty());
//     assert(t.properties.empty());
//     assert(t.constraints.empty());
//     assert(t.dependencies.empty());
//     cout << "testTypeInfoDefaultConstructor passed!" << endl;
// }

// void testTypeInfoParameterizedConstructor() {
//     TypeInfo t("Person", "Mammal");
//     assert(t.typeName == "Person");
//     assert(t.superType == "Mammal");
//     assert(t.properties.empty());
//     assert(t.constraints.empty());
//     assert(t.dependencies.empty());
//     cout << "testTypeInfoParameterizedConstructor passed!" << endl;
// }

// void testAddProperty() {
//     TypeInfo t("Car");
//     t.properties["engine"] = "V8";
//     t.properties["wheels"] = "4";

//     assert(t.properties.size() == 2);
//     assert(t.properties["engine"] == "V8");
//     assert(t.properties["wheels"] == "4");

//     cout << "testAddProperty passed!" << endl;
// }

// void testAddConstraint() {
//     TypeInfo t("LinkedList");
//     t.constraints["T"] = "Number";

//     assert(t.constraints.size() == 1);
//     assert(t.constraints["T"] == "Number");

//     cout << "testAddConstraint passed!" << endl;
// }

// void testDependencies() {
//     TypeInfo t("Graph");
//     t.dependencies.push_back("Node");
//     t.dependencies.push_back("Edge");

//     assert(t.dependencies.size() == 2);
//     assert(t.dependencies[0] == "Node");
//     assert(t.dependencies[1] == "Edge");

//     cout << "testDependencies passed!" << endl;
// }

// int main() {
//     testTypeInfoDefaultConstructor();
//     testTypeInfoParameterizedConstructor();
//     testAddProperty();
//     testAddConstraint();
//     testDependencies();

//     cout << "All TypeInfo tests passed successfully!" << endl;
//     return 0;
// }
