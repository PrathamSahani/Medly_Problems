#include <iostream>
#include <unordered_map>
#include <unordered_set>
#include <vector>
#include <string>

using namespace std;

// Forward Declaration
class TypeGraph;

// **************** Class 1: TypeInfo ****************
class TypeInfo {
public:
    string typeName;
    string superType;
    unordered_map<string, string> properties;
    unordered_map<string, string> constraints;
    vector<string> dependencies;

    TypeInfo() = default;
    TypeInfo(string name, string superT = "") : typeName(name), superType(superT) {}
};

// **************** Class 2: ASTNode ****************
class ASTNode {
public:
    string name;
    vector<string> generics;
    unordered_map<string, string> members;
    vector<string> methods;
    string superType;
    vector<string> dependencies;

    ASTNode(string n) : name(n) {}

    void addGeneric(const string &g) { generics.push_back(g); }
    void addSuperType(const string &s) { superType = s; }
    void addMember(const string &m, const string &t) { members[m] = t; }
    void addMethod(const string &m, const string &returnType) { methods.push_back(m + " -> " + returnType); }
    void addDependency(const string &dep) { dependencies.push_back(dep); }
};

// **************** Class 3: TypeGraph ****************
class TypeGraph {
    unordered_map<string, vector<string>> adjList;
    unordered_set<string> visited;
    unordered_set<string> recursionStack;
    vector<string> cycleWarnings;

public:
    void addEdge(const string &from, const string &to) { adjList[from].push_back(to); }

    const vector<string>& getCycleWarnings() const {
        return cycleWarnings;
    }
    
    bool detectCycleUtil(const string &node) {
        if (recursionStack.find(node) != recursionStack.end()) {
            cycleWarnings.push_back("Higher-order cycle detected in " + node);
            return true;
        }
        if (visited.find(node) != visited.end()) return false;

        visited.insert(node);
        recursionStack.insert(node);

        for (const string &neighbor : adjList[node]) {
            if (detectCycleUtil(neighbor)) return true;
        }

        recursionStack.erase(node);
        return false;
    }

    void detectCycles() {
        for (const auto &pair : adjList) {
            if (visited.find(pair.first) == visited.end()) {
                detectCycleUtil(pair.first);
            }
        }
    }

    void printWarnings() const {
        for (const string &warning : cycleWarnings) {
            cout << "{ \"type\": \"higher_order_cycle_detected\", \"message\": \"" << warning << "\" }" << endl;
        }
    }
};

// **************** Class 4: TypeAliasResolver ****************
class TypeAliasResolver {
    unordered_map<string, string> typeAliases;

public:
    void defineAlias(const string &alias, const string &actualType) { typeAliases[alias] = actualType; }

    string resolveType(const string &type) const {
        auto it = typeAliases.find(type);
        return (it != typeAliases.end()) ? it->second : type;
    }
};

// **************** Class 5: TypeConstraintChecker ****************
class TypeConstraintChecker {
    vector<string> constraintViolations;

public:
    void checkConstraints(const ASTNode &node) {
        if (node.name == "LinkedList<T>") {
            auto it = node.members.find("head");
            if (it != node.members.end() && it->second.find("Number") == string::npos) {
                constraintViolations.push_back("Generic constraint violation in LinkedList<T>: T must be a Number.");
            }
        }
    }

    void printViolations() const {
        for (const string &violation : constraintViolations) {
            cout << "{ \"type\": \"constraint_violation\", \"message\": \"" << violation << "\" }" << endl;
        }
    }
};

// **************** Class 6: TypeOptimizer ****************
class TypeOptimizer {
    vector<string> optimizationSuggestions;

public:
    void autoConvertTypes(const string &fromType, const string &toType) {
        unordered_map<string, vector<string>> conversionRules = {
            {"int", {"float", "double"}},
            {"float", {"double"}}
        };

        auto it = conversionRules.find(fromType);
        if (it != conversionRules.end()) {
            for (const string &validConversion : it->second) {
                if (validConversion == toType) {
                    optimizationSuggestions.push_back("Implicit conversion from " + fromType + " to " + toType + " applied.");
                    return;
                }
            }
        }
    }

    void printOptimizations() const {
        for (const string &suggestion : optimizationSuggestions) {
            cout << "{ \"type\": \"optimization_suggestion\", \"message\": \"" << suggestion << "\" }" << endl;
        }
    }
};

// **************** Class 7: TypeInference ****************
class TypeInference {
    unordered_map<string, TypeInfo> inferredTypes;
    TypeGraph typeGraph;
    TypeAliasResolver aliasResolver;
    TypeConstraintChecker constraintChecker;
    TypeOptimizer optimizer;

public:
    void defineAlias(const string &alias, const string &actualType) { aliasResolver.defineAlias(alias, actualType); }

    void infer(ASTNode node) {
        TypeInfo typeInfo(node.name, node.superType);
        typeInfo.dependencies = node.dependencies;

        for (const auto &member : node.members) {
            string resolvedType = aliasResolver.resolveType(member.second);
            typeInfo.properties[member.first] = resolvedType;
            typeGraph.addEdge(node.name, resolvedType);
        }

        for (const string &method : node.methods) {
            typeInfo.properties[method] = "function";
        }

        inferredTypes[node.name] = typeInfo;

        if (!node.superType.empty()) {
            typeGraph.addEdge(node.name, node.superType);
        }

        constraintChecker.checkConstraints(node);
    }

    void analyzeErrors() {
        typeGraph.detectCycles();
        typeGraph.printWarnings();
        constraintChecker.printViolations();
        optimizer.printOptimizations();
    }

    void printInferredTypes() const {
        cout << "{ \"inferred_types\": {" << endl;
        for (const auto &entry : inferredTypes) {
            cout << "  \"" << entry.first << "\": {" << endl;
            if (!entry.second.superType.empty()) {
                cout << "    \"supertype\": \"" << entry.second.superType << "\"," << endl;
            }
            for (const auto &prop : entry.second.properties) {
                cout << "    \"" << prop.first << "\": \"" << prop.second << "\"," << endl;
            }
            cout << "  }," << endl;
        }
        cout << "}}" << endl;
    }
};

// **************** Class 8: TypeSystemManager ****************
class TypeSystemManager {
    TypeInference inferenceEngine;

public:
    void run() {
        inferenceEngine.defineAlias("Str", "string");
        inferenceEngine.defineAlias("Num", "int");

        ASTNode userType("User");
        userType.addMember("id", "Num");
        userType.addMember("name", "Str");
        userType.addMethod("getProfile", "string");

        ASTNode adminType("Admin");
        adminType.addSuperType("User");
        adminType.addMember("privileges", "string");

        inferenceEngine.infer(userType);
        inferenceEngine.infer(adminType);

        inferenceEngine.analyzeErrors();
        inferenceEngine.printInferredTypes();
    }
};

// **************** Main Function ****************
int startApp() {
    TypeSystemManager manager;
    manager.run();
    return 0;
}
