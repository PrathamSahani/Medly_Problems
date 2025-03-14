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

class EscapeAnalyzer {
private:
    struct ClosureInfo {
        std::string name;
        bool isRecursive;
        bool escapes;
        bool usesSmartPointer;
        bool capturesExternalVariable;
        bool canBeInlined;
        bool hasRaceCondition;
        bool hasMemoryLeak;
        bool isThreadSafe;
        int depth;
        int executionCost;
        std::vector<std::string> references;
    };

    std::unordered_map<std::string, ClosureInfo> closures;
    std::unordered_set<std::string> recursionStack;

    bool isRecursiveClosure(const std::string& closureName) {
        if (recursionStack.count(closureName)) {
            return true;
        }
        recursionStack.insert(closureName);
        for (const std::string& ref : closures[closureName].references) {
            if (isRecursiveClosure(ref)) {
                closures[closureName].isRecursive = true;
                return true;
            }
        }
        recursionStack.erase(closureName);
        return false;
    }

    void calculateDepth(const std::string& name, int currentDepth) {
        if (closures[name].depth < currentDepth) {
            closures[name].depth = currentDepth;
            for (const std::string& ref : closures[name].references) {
                calculateDepth(ref, currentDepth + 1);
            }
        }
    }

    void detectInliningPossibility() {
        for (auto& pair : closures) {
            pair.second.canBeInlined = pair.second.references.empty() && !pair.second.escapes;
        }
    }

    void detectRaceConditions() {
        for (auto& pair : closures) {
            pair.second.hasRaceCondition = pair.second.usesSmartPointer && pair.second.capturesExternalVariable;
        }
    }

    void detectMemoryLeaks() {
        for (auto& pair : closures) {
            pair.second.hasMemoryLeak = pair.second.usesSmartPointer && pair.second.isRecursive;
        }
    }

    void analyzeThreadSafety() {
        for (auto& pair : closures) {
            pair.second.isThreadSafe = !pair.second.hasRaceCondition && !pair.second.capturesExternalVariable;
        }
    }

    void computeExecutionCost() {
        std::priority_queue<std::pair<int, std::string>> costQueue;
    
        for (auto& pair : closures) {
            int baseCost = pair.second.references.size() + (pair.second.isRecursive ? 10 : 0);
            pair.second.executionCost = baseCost;
            costQueue.push(std::make_pair(baseCost, pair.first)); // Use std::make_pair
        }
    
        while (!costQueue.empty()) {
            std::pair<int, std::string> topElement = costQueue.top(); // Extract explicitly
            costQueue.pop();
    
            int cost = topElement.first;
            std::string name = topElement.second;
    
            for (const std::string& ref : closures[name].references) {
                closures[ref].executionCost += cost / 2;
            }
        }
    }    

public:
    void addClosure(const std::string& name, const std::vector<std::string>& calls, bool usesSmartPtr = false, bool capturesVar = false) {
        closures[name] = {name, false, false, usesSmartPtr, capturesVar, false, false, false, false, 0, 0, calls};
    }

    void analyze() {
        for (auto& pair : closures) {
            recursionStack.clear();
            pair.second.isRecursive = isRecursiveClosure(pair.first);
        }

        for (auto& pair : closures) {
            calculateDepth(pair.first, 1);
            if (pair.second.isRecursive || pair.second.usesSmartPointer || pair.second.capturesExternalVariable) {
                pair.second.escapes = true;
            }
        }

        detectInliningPossibility();
        detectRaceConditions();
        detectMemoryLeaks();
        analyzeThreadSafety();
        computeExecutionCost();
    }

    void generateCallGraph() {
        std::cout << "\nClosure Call Graph:\n";
        for (const auto& pair : closures) {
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

        for (const auto& pair : closures) {
            if (!first) json << ",\n";
            first = false;
            json << "    \"" << pair.first << "\": {\n"
                 << "      \"allocation\": \"" << (pair.second.escapes ? "heap" : "stack") << "\",\n"
                 << "      \"reason\": \"" 
                 << (pair.second.isRecursive ? "Closure escapes via recursion" 
                     : pair.second.usesSmartPointer ? "Closure escapes due to smart pointer allocation" 
                     : pair.second.capturesExternalVariable ? "Closure escapes due to external variable capture" 
                     : "Closure does not escape") 
                 << "\",\n"
                 << "      \"complexity\": \"" << pair.second.depth << "\",\n"
                 << "      \"execution_cost\": \"" << pair.second.executionCost << "\",\n"
                 << "      \"can_be_inlined\": \"" << (pair.second.canBeInlined ? "yes" : "no") << "\",\n"
                 << "      \"race_condition_risk\": \"" << (pair.second.hasRaceCondition ? "high" : "low") << "\",\n"
                 << "      \"memory_leak_risk\": \"" << (pair.second.hasMemoryLeak ? "yes" : "no") << "\",\n"
                 << "      \"thread_safe\": \"" << (pair.second.isThreadSafe ? "yes" : "no") << "\"\n    }";
        }

        json << "\n  },\n  \"warnings\": [\n";
        first = true;

        for (const auto& pair : closures) {
            if (pair.second.escapes || pair.second.hasRaceCondition || pair.second.hasMemoryLeak) {
                if (!first) json << ",\n";
                first = false;
                std::string severity = pair.second.isRecursive ? "High" 
                                     : pair.second.hasMemoryLeak ? "Medium" 
                                     : pair.second.hasRaceCondition ? "Medium"
                                     : "Low";
                json << "    {\n      \"severity\": \"" << severity << "\",\n"
                     << "      \"type\": \"potential_issue\",\n"
                     << "      \"location\": \"closure:" << pair.first << "\",\n"
                     << "      \"message\": \"" 
                     << (pair.second.hasMemoryLeak ? "Potential memory leak due to recursive smart pointer use"
                         : pair.second.hasRaceCondition ? "Race condition risk due to captured external variable"
                         : "Closure escapes and cannot be stack-allocated") 
                     << "\"\n    }";
            }
        }

        json << "\n  ]\n}";
        return json.str();
    }
};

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
