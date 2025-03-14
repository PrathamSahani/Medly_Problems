#include <iostream>
#include <functional>
#include <unordered_map>
#include <unordered_set>
#include <vector>
#include <string>
#include <sstream>
#include <memory>
#include <queue>
#include <thread>

// Data structure to store closure details
struct ClosureInfo {
    std::string name;
    bool isRecursive = false;
    bool escapes = false;
    bool usesSmartPointer = false;
    bool capturesExternalVariable = false;
    bool canBeInlined = false;
    bool hasRaceCondition = false;
    bool hasMemoryLeak = false;
    bool isThreadSafe = false;
    int depth = 0;
    int executionCost = 0;
    std::vector<std::string> references;
};

// Manages closures in the system
class ClosureManager {
public:
    std::unordered_map<std::string, ClosureInfo> closures;

    void addClosure(const std::string& name, const std::vector<std::string>& calls, 
                    bool usesSmartPtr = false, bool capturesVar = false) {
        closures[name] = {name, false, false, usesSmartPtr, capturesVar, false, false, false, false, 0, 0, calls};
    }
};

// Detects recursive closures
class RecursionDetector {
private:
    std::unordered_set<std::string> recursionStack;

public:
    bool isRecursiveClosure(const std::string& closureName, ClosureManager& manager) {
        if (recursionStack.count(closureName)) return true;
        recursionStack.insert(closureName);

        for (const std::string& ref : manager.closures[closureName].references) {
            if (isRecursiveClosure(ref, manager)) {
                manager.closures[closureName].isRecursive = true;
                return true;
            }
        }

        recursionStack.erase(closureName);
        return false;
    }
};

// Computes depth of closures in the call graph
class DepthCalculator {
public:
    void calculateDepth(const std::string& name, int currentDepth, ClosureManager& manager) {
        if (manager.closures[name].depth < currentDepth) {
            manager.closures[name].depth = currentDepth;
            for (const std::string& ref : manager.closures[name].references) {
                calculateDepth(ref, currentDepth + 1, manager);
            }
        }
    }
};

// Determines if a closure can be inlined
class InliningAnalyzer {
public:
    void detectInliningPossibility(ClosureManager& manager) {
        for (auto& pair : manager.closures) {
            pair.second.canBeInlined = pair.second.references.empty() && !pair.second.escapes;
        }
    }
};

// Detects race conditions
class RaceConditionAnalyzer {
public:
    void detectRaceConditions(ClosureManager& manager) {
        for (auto& pair : manager.closures) {
            pair.second.hasRaceCondition = pair.second.usesSmartPointer && pair.second.capturesExternalVariable;
        }
    }
};

// Detects potential memory leaks
class MemoryLeakAnalyzer {
public:
    void detectMemoryLeaks(ClosureManager& manager) {
        for (auto& pair : manager.closures) {
            pair.second.hasMemoryLeak = pair.second.usesSmartPointer && pair.second.isRecursive;
        }
    }
};

// Main analysis class
class EscapeAnalyzer {
public:
    ClosureManager manager;
    RecursionDetector recursionDetector;
    DepthCalculator depthCalculator;
    InliningAnalyzer inliningAnalyzer;
    RaceConditionAnalyzer raceConditionAnalyzer;
    MemoryLeakAnalyzer memoryLeakAnalyzer;

    
    void analyzeThreadSafety() {
        for (auto& pair : manager.closures) {
            pair.second.isThreadSafe = !pair.second.hasRaceCondition && !pair.second.capturesExternalVariable;
        }
    }

    void computeExecutionCost() {
        std::priority_queue<std::pair<int, std::string>> costQueue;
        for (auto& pair : manager.closures) {
            int baseCost = pair.second.references.size() + (pair.second.isRecursive ? 10 : 0);
            pair.second.executionCost = baseCost;
            costQueue.push(std::make_pair(baseCost, pair.first));
        }

        while (!costQueue.empty()) {
            std::pair<int, std::string> topElement = costQueue.top();
            costQueue.pop();

            int cost = topElement.first;
            std::string name = topElement.second;

            for (const std::string& ref : manager.closures[name].references) {
                manager.closures[ref].executionCost += cost / 2;
            }
        }
    }

public:
    void addClosure(const std::string& name, const std::vector<std::string>& calls, bool usesSmartPtr = false, bool capturesVar = false) {
        manager.addClosure(name, calls, usesSmartPtr, capturesVar);
    }

    void analyze() {
        for (auto& pair : manager.closures) {
            recursionDetector.isRecursiveClosure(pair.first, manager);
        }

        for (auto& pair : manager.closures) {
            depthCalculator.calculateDepth(pair.first, 1, manager);
            if (pair.second.isRecursive || pair.second.usesSmartPointer || pair.second.capturesExternalVariable) {
                pair.second.escapes = true;
            }
        }

        inliningAnalyzer.detectInliningPossibility(manager);
        raceConditionAnalyzer.detectRaceConditions(manager);
        memoryLeakAnalyzer.detectMemoryLeaks(manager);
        analyzeThreadSafety();
        computeExecutionCost();
    }

    void generateCallGraph() {
        std::cout << "\nClosure Call Graph:\n";
        for (const auto& pair : manager.closures) {
            std::cout << pair.first << " -> [";
            for (size_t i = 0; i < pair.second.references.size(); ++i) {
                std::cout << pair.second.references[i];
                if (i != pair.second.references.size() - 1) std::cout << ", ";
            }
            std::cout << "]\n";
        }
    }

    std::string generateReport() {
        std::ostringstream json;
        json << "{\n  \"escape_analysis\": {\n";
        bool first = true;

        for (const auto& pair : manager.closures) {
            if (!first) json << ",\n";
            first = false;
            json << "    \"" << pair.first << "\": {\n"
                 << "      \"allocation\": \"" << (pair.second.escapes ? "heap" : "stack") << "\",\n"
                 << "      \"complexity\": \"" << pair.second.depth << "\",\n"
                 << "      \"execution_cost\": \"" << pair.second.executionCost << "\",\n"
                 << "      \"can_be_inlined\": \"" << (pair.second.canBeInlined ? "yes" : "no") << "\",\n"
                 << "      \"thread_safe\": \"" << (pair.second.isThreadSafe ? "yes" : "no") << "\"\n    }";
        }

        json << "\n  }\n}";
        return json.str();
    }
};

// Main function
int startApp() {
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
    std::cout << analyzer.generateReport() << std::endl;
    analyzer.generateCallGraph();
    return 0;
}
