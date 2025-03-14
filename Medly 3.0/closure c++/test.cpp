#include <iostream>
#include <cassert>
#include "main1.cpp"  // Assuming ClosureInfo is in a separate header file
#include <iostream>
#include <cassert>
#include <sstream>
#include <vector>
#include <algorithm>

void test_generateReport() {
    EscapeAnalyzer analyzer;
    analyzer.addClosure("factorial", {"factorial"});
    analyzer.addClosure("square", {});
    analyzer.addClosure("lambda_heap", {}, true);
    analyzer.addClosure("nestedClosure", {"square", "factorial"}, false, true);
    analyzer.addClosure("deepNested", {"nestedClosure"});
    analyzer.addClosure("parallelRisk", {"factorial"}, true, true);
    analyzer.addClosure("leakyClosure", {"deepNested"}, true, false);
    analyzer.addClosure("threadSafeFunc", {"square"}, false, false);
    
    analyzer.analyze();
    std::string report = analyzer.generateReport();
    
    assert(report.find("\"factorial\":") != std::string::npos);
    assert(report.find("\"allocation\": \"heap\"") != std::string::npos);
    assert(report.find("\"can_be_inlined\": \"no\"") != std::string::npos);
    assert(report.find("\"thread_safe\": \"no\"") != std::string::npos);
    
    std::cout << "test_generateReport passed!\n";
}

void test_analyze() {
    EscapeAnalyzer analyzer;
    analyzer.addClosure("factorial", {"factorial"});
    analyzer.addClosure("independent", {});
    analyzer.addClosure("safeClosure", {"independent"}, false, false);
    
    analyzer.analyze();
    
    // Check recursion detection
    assert(analyzer.manager.closures["factorial"].isRecursive);
    
    // Check depth calculation
    assert(analyzer.manager.closures["independent"].depth == 1);
    assert(analyzer.manager.closures["safeClosure"].depth == 2);
    
    // Check escape analysis
    assert(!analyzer.manager.closures["independent"].escapes);
    assert(analyzer.manager.closures["factorial"].escapes);
    
    // Check inlining detection
    assert(analyzer.manager.closures["independent"].canBeInlined);
    assert(!analyzer.manager.closures["factorial"].canBeInlined);
    
    std::cout << "test_analyze passed!\n";
}

int main() {
    test_generateReport();
    test_analyze();
    return 0;
}



// void testAddClosure() {
//     EscapeAnalyzer analyzer;
//     analyzer.addClosure("testClosure", {"dependency1", "dependency2"}, true, true);

//     assert(analyzer.manager.closures.find("testClosure") != analyzer.manager.closures.end());
//     assert(analyzer.manager.closures["testClosure"].references.size() == 2);
//     assert(analyzer.manager.closures["testClosure"].usesSmartPointer == true);
//     assert(analyzer.manager.closures["testClosure"].capturesExternalVariable == true);

//     std::cout << "testAddClosure passed!\n";
// }



// void testGenerateCallGraph() {
//     EscapeAnalyzer analyzer;
//     analyzer.addClosure("A", {"B", "C"});
//     analyzer.addClosure("B", {});
//     analyzer.addClosure("C", {"D"});
//     analyzer.addClosure("D", {});

//     std::ostringstream callGraphOutput;
//     std::streambuf* originalCout = std::cout.rdbuf(callGraphOutput.rdbuf()); // Redirect std::cout
//     analyzer.generateCallGraph();
//     std::cout.rdbuf(originalCout); // Restore std::cout

//     // Capture the output as a vector of lines
//     std::vector<std::string> actualLines;
//     std::istringstream stream(callGraphOutput.str());
//     std::string line;
    
//     while (std::getline(stream, line)) {
//         if (!line.empty()) actualLines.push_back(line);
//     }

//     // Expected output as a sorted vector
//     std::vector<std::string> expectedLines = {
//         "Closure Call Graph:",
//         "A -> [B, C]",
//         "B -> []",
//         "C -> [D]",
//         "D -> []"
//     };

//     // Sort both vectors to make the comparison order-independent
//     std::sort(actualLines.begin(), actualLines.end());
//     std::sort(expectedLines.begin(), expectedLines.end());

//     // Compare sorted outputs
//     assert(actualLines == expectedLines);

//     std::cout << "testGenerateCallGraph passed!\n";
// }



// int main() {
//     testAddClosure();
//     testGenerateCallGraph();
   

//     std::cout << "All tests passed successfully!\n";
//     return 0;
// }


// void testAnalyzeThreadSafety() {
//     EscapeAnalyzer analyzer;
    
//     // Non-thread-safe closure due to race condition
//     analyzer.addClosure("nonSafe", {}, true, true);
    
//     // Thread-safe closure (no external captures or race conditions)
//     analyzer.addClosure("safeClosure", {}, false, false);
    
//     analyzer.analyze();
    
//     assert(!analyzer.manager.closures["nonSafe"].isThreadSafe);
//     assert(analyzer.manager.closures["safeClosure"].isThreadSafe);
    
//     std::cout << "testAnalyzeThreadSafety passed.\n";
// }

// void testComputeExecutionCost() {
//     EscapeAnalyzer analyzer;
    
//     analyzer.addClosure("A", {"B", "C"}); // Base cost 2
//     analyzer.addClosure("B", {"D"});       // Base cost 1
//     analyzer.addClosure("C", {});           // Base cost 0
//     analyzer.addClosure("D", {});           // Base cost 0
    
//     analyzer.analyze();
    
//     assert(analyzer.manager.closures["A"].executionCost >= 2);
//     assert(analyzer.manager.closures["B"].executionCost >= 1);
//     assert(analyzer.manager.closures["C"].executionCost >= 0);
//     assert(analyzer.manager.closures["D"].executionCost >= 0);
    
//     std::cout << "testComputeExecutionCost passed.\n";
// }

// int main() {
//     testAnalyzeThreadSafety();
//     testComputeExecutionCost();
//     std::cout << "All tests passed successfully.\n";
//     return 0;
// }

// ===
// void test_no_memory_leak() {
//     ClosureManager manager;
//     manager.addClosure("simpleFunc", {});
//     MemoryLeakAnalyzer analyzer;
//     analyzer.detectMemoryLeaks(manager);
//     assert(manager.closures["simpleFunc"].hasMemoryLeak == false);
//     std::cout << "test_no_memory_leak passed!\n";
// }

// void test_memory_leak_with_smart_pointer() {
//     ClosureManager manager;
//     manager.addClosure("leakyFunc", {}, true, false); // Uses smart pointer but not recursive
//     MemoryLeakAnalyzer analyzer;
//     analyzer.detectMemoryLeaks(manager);
//     assert(manager.closures["leakyFunc"].hasMemoryLeak == false);
//     std::cout << "test_memory_leak_with_smart_pointer passed!\n";
// }

// void test_memory_leak_with_recursion() {
//     ClosureManager manager;
//     manager.addClosure("recursiveFunc", {"recursiveFunc"}, false, false); // Recursive but no smart pointer
//     MemoryLeakAnalyzer analyzer;
//     analyzer.detectMemoryLeaks(manager);
//     assert(manager.closures["recursiveFunc"].hasMemoryLeak == false);
//     std::cout << "test_memory_leak_with_recursion passed!\n";
// }


// int main() {
//     test_no_memory_leak();
//     test_memory_leak_with_smart_pointer();
//     test_memory_leak_with_recursion();
    
//     std::cout << "All MemoryLeakAnalyzer tests passed!\n";
//     return 0;
// }

// void test_race_condition_detection() {
//     ClosureManager manager;
//     RaceConditionAnalyzer analyzer;

//     // Case 1: Closure without smart pointer usage and without external variable capture (No race condition)
//     manager.addClosure("safeClosure", {}, false, false);
//     analyzer.detectRaceConditions(manager);
//     assert(manager.closures["safeClosure"].hasRaceCondition == false);

//     // Case 2: Closure with smart pointer usage but without external variable capture (No race condition)
//     manager.addClosure("smartPtrOnly", {}, true, false);
//     analyzer.detectRaceConditions(manager);
//     assert(manager.closures["smartPtrOnly"].hasRaceCondition == false);

//     // Case 3: Closure without smart pointer usage but with external variable capture (No race condition)
//     manager.addClosure("capturesVarOnly", {}, false, true);
//     analyzer.detectRaceConditions(manager);
//     assert(manager.closures["capturesVarOnly"].hasRaceCondition == false);

//     // Case 4: Closure with both smart pointer usage and external variable capture (Race condition detected)
//     manager.addClosure("raceConditionClosure", {}, true, true);
//     analyzer.detectRaceConditions(manager);
//     assert(manager.closures["raceConditionClosure"].hasRaceCondition == true);

//     std::cout << "All RaceConditionAnalyzer test cases passed!\n";
// }

// int main() {
//     test_race_condition_detection();
//     return 0;
// }


// void testInliningWithNoReferences() {
//     ClosureManager manager;
//     manager.addClosure("simpleClosure", {});
//     InliningAnalyzer analyzer;
//     analyzer.detectInliningPossibility(manager);
//     assert(manager.closures["simpleClosure"].canBeInlined == true);
//     std::cout << "testInliningWithNoReferences passed!\n";
// }

// void testInliningWithReferences() {
//     ClosureManager manager;
//     manager.addClosure("callerClosure", {"calleeClosure"});
//     InliningAnalyzer analyzer;
//     analyzer.detectInliningPossibility(manager);
//     assert(manager.closures["callerClosure"].canBeInlined == false);
//     std::cout << "testInliningWithReferences passed!\n";
// }

// void testInliningWithEscape() {
//     ClosureManager manager;
//     manager.addClosure("escapingClosure", {});
//     manager.closures["escapingClosure"].escapes = true;
//     InliningAnalyzer analyzer;
//     analyzer.detectInliningPossibility(manager);
//     assert(manager.closures["escapingClosure"].canBeInlined == false);
//     std::cout << "testInliningWithEscape passed!\n";
// }

// void runTests() {
//     testInliningWithNoReferences();
//     testInliningWithReferences();
//     testInliningWithEscape();
//     std::cout << "All tests passed!\n";
// }

// int main() {
//     runTests();
//     return 0;
// }


// void test_single_closure() {
//     ClosureManager manager;
//     DepthCalculator depthCalculator;
//     manager.addClosure("A", {});
//     depthCalculator.calculateDepth("A", 1, manager);
//     assert(manager.closures["A"].depth == 1);
// }

// void test_direct_dependency() {
//     ClosureManager manager;
//     DepthCalculator depthCalculator;
//     manager.addClosure("A", {"B"});
//     manager.addClosure("B", {});
//     depthCalculator.calculateDepth("A", 1, manager);
//     assert(manager.closures["A"].depth == 1);
//     assert(manager.closures["B"].depth == 2);
// }

// void test_nested_dependency() {
//     ClosureManager manager;
//     DepthCalculator depthCalculator;
//     manager.addClosure("A", {"B"});
//     manager.addClosure("B", {"C"});
//     manager.addClosure("C", {});
//     depthCalculator.calculateDepth("A", 1, manager);
//     assert(manager.closures["A"].depth == 1);
//     assert(manager.closures["B"].depth == 2);
//     assert(manager.closures["C"].depth == 3);
// }

// void test_recursive_closure() {
//     ClosureManager manager;
//     DepthCalculator depthCalculator;
//     manager.addClosure("A", {"A"});
//     depthCalculator.calculateDepth("A", 1, manager);
//     assert(manager.closures["A"].depth == 1);
// }

// void test_multiple_dependencies() {
//     ClosureManager manager;
//     DepthCalculator depthCalculator;
//     manager.addClosure("A", {"B", "C"});
//     manager.addClosure("B", {"D"});
//     manager.addClosure("C", {"D"});
//     manager.addClosure("D", {});
//     depthCalculator.calculateDepth("A", 1, manager);
//     assert(manager.closures["A"].depth == 1);
//     assert(manager.closures["B"].depth == 2);
//     assert(manager.closures["C"].depth == 2);
//     assert(manager.closures["D"].depth == 3);

// }

// int main() {
//     test_single_closure();
//     test_direct_dependency();
//     test_nested_dependency();
//     test_recursive_closure();
//     test_multiple_dependencies();
//     std::cout << "All DepthCalculator tests passed!\n";
//     return 0;
// }



// void test_non_recursive_closure() {
//     ClosureManager manager;
//     manager.addClosure("A", {});
//     RecursionDetector detector;
//     assert(!detector.isRecursiveClosure("A", manager));
//     std::cout << "Test Non-Recursive Closure Passed\n";
// }

// void test_direct_recursive_closure() {
//     ClosureManager manager;
//     manager.addClosure("A", {"A"});
//     RecursionDetector detector;
//     assert(detector.isRecursiveClosure("A", manager));
//     assert(manager.closures["A"].isRecursive);
//     std::cout << "Test Direct Recursive Closure Passed\n";
// }

// void test_indirect_recursive_closure() {
//     ClosureManager manager;
//     manager.addClosure("A", {"B"});
//     manager.addClosure("B", {"A"});
//     RecursionDetector detector;
//     assert(detector.isRecursiveClosure("A", manager));
//     assert(manager.closures["A"].isRecursive);
//     assert(manager.closures["B"].isRecursive);
//     std::cout << "Test Indirect Recursive Closure Passed\n";
// }

// void test_multi_level_indirect_recursion() {
//     ClosureManager manager;
//     manager.addClosure("A", {"B"});
//     manager.addClosure("B", {"C"});
//     manager.addClosure("C", {"A"});
//     RecursionDetector detector;
//     assert(detector.isRecursiveClosure("A", manager));
//     assert(manager.closures["A"].isRecursive);
//     assert(manager.closures["B"].isRecursive);
//     assert(manager.closures["C"].isRecursive);
//     std::cout << "Test Multi-Level Indirect Recursion Passed\n";
// }

// void test_no_recursion_with_multiple_closures() {
//     ClosureManager manager;
//     manager.addClosure("A", {"B"});
//     manager.addClosure("B", {"C"});
//     manager.addClosure("C", {});
//     RecursionDetector detector;
//     assert(!detector.isRecursiveClosure("A", manager));
//     assert(!detector.isRecursiveClosure("B", manager));
//     assert(!detector.isRecursiveClosure("C", manager));
//     std::cout << "Test No Recursion With Multiple Closures Passed\n";
// }

// int main() {
//     test_non_recursive_closure();
//     test_direct_recursive_closure();
//     test_indirect_recursive_closure();
//     test_multi_level_indirect_recursion();
//     test_no_recursion_with_multiple_closures();
//     std::cout << "All RecursionDetector tests passed!\n";
//     return 0;
// }

// void test_add_closure() {
//     ClosureManager manager;
//     manager.addClosure("testClosure", {"otherClosure"}, true, true);
    
//     assert(manager.closures.find("testClosure") != manager.closures.end());
//     assert(manager.closures["testClosure"].name == "testClosure");
//     assert(manager.closures["testClosure"].usesSmartPointer == true);
//     assert(manager.closures["testClosure"].capturesExternalVariable == true);
//     assert(manager.closures["testClosure"].references.size() == 1);
//     assert(manager.closures["testClosure"].references[0] == "otherClosure");
    
//     std::cout << "test_add_closure passed!\n";
// }

// void test_add_multiple_closures() {
//     ClosureManager manager;
//     manager.addClosure("A", {"B"});
//     manager.addClosure("B", {"C"}, true);
//     manager.addClosure("C", {}, false, true);
    
//     assert(manager.closures.find("A") != manager.closures.end());
//     assert(manager.closures.find("B") != manager.closures.end());
//     assert(manager.closures.find("C") != manager.closures.end());
//     assert(manager.closures["B"].usesSmartPointer == true);
//     assert(manager.closures["C"].capturesExternalVariable == true);
    
//     std::cout << "test_add_multiple_closures passed!\n";
// }

// void test_closure_references() {
//     ClosureManager manager;
//     manager.addClosure("funcA", {"funcB", "funcC"});
    
//     assert(manager.closures["funcA"].references.size() == 2);
//     assert(manager.closures["funcA"].references[0] == "funcB");
//     assert(manager.closures["funcA"].references[1] == "funcC");
    
//     std::cout << "test_closure_references passed!\n";
// }

// void test_no_references() {
//     ClosureManager manager;
//     manager.addClosure("independent", {});
    
//     assert(manager.closures["independent"].references.empty());
    
//     std::cout << "test_no_references passed!\n";
// }

// int main() {
//     test_add_closure();
//     test_add_multiple_closures();
//     test_closure_references();
//     test_no_references();
    
//     std::cout << "All tests passed successfully!\n";
//     return 0;
// }


// void testDefaultInitialization() {
//     ClosureInfo closure;
//     assert(closure.name.empty());
//     assert(closure.isRecursive == false);
//     assert(closure.escapes == false);
//     assert(closure.usesSmartPointer == false);
//     assert(closure.capturesExternalVariable == false);
//     assert(closure.canBeInlined == false);
//     assert(closure.hasRaceCondition == false);
//     assert(closure.hasMemoryLeak == false);
//     assert(closure.isThreadSafe == false);
//     assert(closure.depth == 0);
//     assert(closure.executionCost == 0);
//     assert(closure.references.empty());
//     std::cout << "testDefaultInitialization passed.\n";
// }

// void testCustomInitialization() {
//     ClosureInfo closure{"testClosure", true, true, true, true, true, true, true, true, 5, 20, {"ref1", "ref2"}};
//     assert(closure.name == "testClosure");
//     assert(closure.isRecursive == true);
//     assert(closure.escapes == true);
//     assert(closure.usesSmartPointer == true);
//     assert(closure.capturesExternalVariable == true);
//     assert(closure.canBeInlined == true);
//     assert(closure.hasRaceCondition == true);
//     assert(closure.hasMemoryLeak == true);
//     assert(closure.isThreadSafe == true);
//     assert(closure.depth == 5);
//     assert(closure.executionCost == 20);
//     assert(closure.references.size() == 2);
//     assert(closure.references[0] == "ref1");
//     assert(closure.references[1] == "ref2");
//     std::cout << "testCustomInitialization passed.\n";
// }

// void testModification() {
//     ClosureInfo closure;
//     closure.name = "modifiedClosure";
//     closure.isRecursive = true;
//     closure.escapes = true;
//     closure.usesSmartPointer = true;
//     closure.capturesExternalVariable = true;
//     closure.canBeInlined = true;
//     closure.hasRaceCondition = true;
//     closure.hasMemoryLeak = true;
//     closure.isThreadSafe = true;
//     closure.depth = 3;
//     closure.executionCost = 15;
//     closure.references = {"refA", "refB"};
    
//     assert(closure.name == "modifiedClosure");
//     assert(closure.isRecursive == true);
//     assert(closure.escapes == true);
//     assert(closure.usesSmartPointer == true);
//     assert(closure.capturesExternalVariable == true);
//     assert(closure.canBeInlined == true);
//     assert(closure.hasRaceCondition == true);
//     assert(closure.hasMemoryLeak == true);
//     assert(closure.isThreadSafe == true);
//     assert(closure.depth == 3);
//     assert(closure.executionCost == 15);
//     assert(closure.references.size() == 2);
//     assert(closure.references[0] == "refA");
//     assert(closure.references[1] == "refB");
    
//     std::cout << "testModification passed.\n";
// }

// int main() {
//     testDefaultInitialization();
//     testCustomInitialization();
//     testModification();
//     std::cout << "All tests passed successfully.\n";
//     return 0;
// }