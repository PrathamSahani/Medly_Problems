#include <iostream>
#include <unordered_map>
#include <unordered_set>
#include <vector>
#include <string>
#include <sstream>

using namespace std;

struct TypeInfo {
    string typeName;
    string superType;
    unordered_map<string, string> properties;
    unordered_map<string, string> constraints;
    vector<string> dependencies; 
};


class ASTNode {
public:
    string name;
    vector<string> generics;
    unordered_map<string, string> members;
    vector<string> methods;
    string superType;
    vector<string> dependencies; 

    ASTNode(string n) : name(n) {}

    void addGeneric(string g) {
        generics.push_back(g);
    }

    void addSuperType(string s) {
        superType = s;
    }

    void addMember(string m, string t) {
        members[m] = t;
    }

    void addMethod(string m, string returnType) {
        methods.push_back(m + " -> " + returnType);
    }

    void addDependency(string dep) {
        dependencies.push_back(dep);
    }
};

class TypeGraph {
    unordered_map<string, vector<string>> adjList;
    unordered_set<string> visited;
    unordered_set<string> recursionStack;
    vector<string> cycleWarnings;

public:
    void addEdge(string from, string to) {
        adjList[from].push_back(to);
    }

    bool detectCycleUtil(string node) {
        if (recursionStack.find(node) != recursionStack.end()) {
            cycleWarnings.push_back("Higher-order cycle detected in " + node);
            return true;
        }

        if (visited.find(node) != visited.end()) return false;

        visited.insert(node);
        recursionStack.insert(node);

        for (string neighbor : adjList[node]) {
            if (detectCycleUtil(neighbor)) return true;
        }

        recursionStack.erase(node);
        return false;
    }

    void detectCycles() {
        for (auto &pair : adjList) {
            if (visited.find(pair.first) == visited.end()) {
                detectCycleUtil(pair.first);
            }
        }
    }

    void printWarnings() {
        for (string warning : cycleWarnings) {
            cout << "{ \"type\": \"higher_order_cycle_detected\", \"message\": \"" << warning << "\" }" << endl;
        }
    }
};

class TypeInference {
    unordered_map<string, TypeInfo> inferredTypes;
    unordered_map<string, string> typeAliases; 
    TypeGraph typeGraph;
    vector<string> constraintViolations;
    vector<string> optimizationSuggestions; 

public:
    void defineAlias(string alias, string actualType) {
        typeAliases[alias] = actualType;
    }

    void infer(ASTNode node) {
        TypeInfo typeInfo;
        typeInfo.typeName = node.name;
        typeInfo.superType = node.superType;
        typeInfo.dependencies = node.dependencies;

        for (auto &member : node.members) {
            string resolvedType = resolveType(member.second);
            typeInfo.properties[member.first] = resolvedType;
            typeGraph.addEdge(node.name, resolvedType);
        }

        for (string method : node.methods) {
            typeInfo.properties[method] = "function";
        }

        inferredTypes[node.name] = typeInfo;

        if (!node.superType.empty()) {
            typeGraph.addEdge(node.name, node.superType);
        }

        checkConstraints(node);
    }

    string resolveType(string type) {
        if (typeAliases.find(type) != typeAliases.end()) {
            return typeAliases[type]; 
        }
        if (inferredTypes.find(type) != inferredTypes.end()) {
            return inferredTypes[type].typeName;
        }
        return type;
    }

    void checkConstraints(ASTNode node) {
        if (node.name == "LinkedList<T>") {
            if (node.members.find("head") != node.members.end() && node.members["head"].find("Number") == string::npos) {
                constraintViolations.push_back("Generic constraint violation in LinkedList<T>: T must be a Number.");
            }
        }
    }

    void autoConvertTypes(string &fromType, string &toType) {
        unordered_map<string, vector<string>> conversionRules = {
            {"int", {"float", "double"}},
            {"float", {"double"}}
        };

        if (conversionRules.find(fromType) != conversionRules.end()) {
            for (string validConversion : conversionRules[fromType]) {
                if (validConversion == toType) {
                    optimizationSuggestions.push_back("Implicit conversion from " + fromType + " to " + toType + " applied.");
                    return;
                }
            }
        }
    }

    void printInferredTypes() {
        cout << "{ \"inferred_types\": {" << endl;
        for (auto &entry : inferredTypes) {
            cout << "  \"" << entry.first << "\": {" << endl;
            if (!entry.second.superType.empty()) {
                cout << "    \"supertype\": \"" << entry.second.superType << "\"," << endl;
            }
            for (auto &prop : entry.second.properties) {
                cout << "    \"" << prop.first << "\": \"" << prop.second << "\"," << endl;
            }
            cout << "  }," << endl;
        }
        cout << "}}" << endl;
    }

    void analyzeErrors() {
        typeGraph.detectCycles();
        typeGraph.printWarnings();

        for (string violation : constraintViolations) {
            cout << "{ \"type\": \"constraint_violation\", \"message\": \"" << violation << "\" }" << endl;
        }

        for (string suggestion : optimizationSuggestions) {
            cout << "{ \"type\": \"optimization_suggestion\", \"message\": \"" << suggestion << "\" }" << endl;
        }
    }
};

int startApp() {
    TypeInference engine;

    engine.defineAlias("Str", "string");
    engine.defineAlias("Num", "int");

    ASTNode userType("User");
    userType.addMember("id", "Num");
    userType.addMember("name", "Str");
    userType.addMethod("getProfile", "string");

    ASTNode adminType("Admin");
    adminType.addSuperType("User");
    adminType.addMember("privileges", "string");

    engine.infer(userType);
    engine.infer(adminType);

    engine.analyzeErrors();
    engine.printInferredTypes();

    return 0;
}
