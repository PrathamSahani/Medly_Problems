#include <iostream>
#include <unordered_map>
#include <list>
#include <vector>
#include <ctime>
#include <sstream>
#include <climits>

using namespace std;

struct Entry {
    string value;
    time_t expiry;
    int frequency; 
    list<string>::iterator lruIterator;
};

class InMemoryStore {
private:
    unordered_map<string, Entry> store;
    list<string> lruList;
    unordered_map<string, int> frequencyMap;
    size_t memoryLimit;
    vector<string> evictionLog;
    vector<string> operationLog;

    const int MAX_TTL = 86400;  // 24 hours

public:
    InMemoryStore(size_t limit) : memoryLimit(limit) {}

    time_t currentTime() {
        return time(nullptr);
    }

    void logOperation(const string& operation) {
        stringstream ss;
        ss << "{\"timestamp\": \"" << currentTime() << "\", \"operation\": \"" << operation << "\"}";
        operationLog.push_back(ss.str());
    }

    void set(string key, string value, int ttl = -1) {
        if (ttl > MAX_TTL) {
            cout << "TTL exceeds max limit of " << MAX_TTL << " seconds.\n";
            return;
        }

        time_t expiry = (ttl > 0) ? currentTime() + ttl : -1;

        if (store.find(key) != store.end()) {
            store[key].value = value;
            store[key].expiry = expiry;
            store[key].frequency++;
            lruList.erase(store[key].lruIterator);
        } else {
            if (store.size() >= memoryLimit) {
                evictKey();
            }
            store[key] = {value, expiry, 1};
        }

        lruList.push_front(key);
        store[key].lruIterator = lruList.begin();
        frequencyMap[key]++;
        
        logOperation("SET " + key);
    }

    string get(string key) {
        if (store.find(key) == store.end()) return "NULL";
        if (store[key].expiry != -1 && currentTime() > store[key].expiry) {
            removeExpiredKey(key);
            return "NULL";
        }

        lruList.erase(store[key].lruIterator);
        lruList.push_front(key);
        store[key].lruIterator = lruList.begin();
        store[key].frequency++;
        frequencyMap[key]++;

        logOperation("GET " + key);
        return store[key].value;
    }

    string deleteKey(string key) {
        if (store.find(key) == store.end()) return "Key not found";

        lruList.erase(store[key].lruIterator);
        frequencyMap.erase(key);
        store.erase(key);
        logOperation("DELETE " + key);
        return "success";
    }

    void evictKey() {
        if (store.empty()) return;

        string evictKey = "";
        if (!lruList.empty()) {
            evictKey = lruList.back();
        } else {
            int minFreq = INT_MAX;
            for (auto &p : frequencyMap) {
                if (p.second < minFreq) {
                    minFreq = p.second;
                    evictKey = p.first;
                }
            }
        }

        if (!evictKey.empty()) {
            evictionLog.push_back("{\"key\": \"" + evictKey + "\", \"reason\": \"Evicted due to memory limit\"}");
            deleteKey(evictKey);
        }
    }

    void purgeExpiredKeys() {
        vector<string> expiredKeys;
        for (auto it = store.begin(); it != store.end();) {
            if (it->second.expiry != -1 && currentTime() > it->second.expiry) {
                expiredKeys.push_back(it->first);
                lruList.erase(it->second.lruIterator);
                frequencyMap.erase(it->first);
                it = store.erase(it);
            } else {
                ++it;
            }
        }

        for (const string &key : expiredKeys) {
            evictionLog.push_back("{\"key\": \"" + key + "\", \"reason\": \"TTL expired\"}");
        }
    }

    void removeExpiredKey(string key) {
        if (store.find(key) == store.end()) return;
        evictionLog.push_back("{\"key\": \"" + key + "\", \"reason\": \"TTL expired\"}");
        deleteKey(key);
    }

    void clearAll() {
        store.clear();
        lruList.clear();
        frequencyMap.clear();
        evictionLog.clear();
        logOperation("CLEAR_ALL");
        cout << "All keys cleared.\n";
    }

    bool exists(string key) {
        if (store.find(key) == store.end()) return false;
        if (store[key].expiry != -1 && currentTime() > store[key].expiry) {
            removeExpiredKey(key);
            return false;
        }
        return true;
    }

    void bulkSet(vector<vector<string>> keys) {
        for (auto &cmd : keys) {
            int ttl = (cmd.size() == 3) ? stoi(cmd[2]) : -1;
            set(cmd[0], cmd[1], ttl);
        }
    }

    void bulkDelete(vector<string> keys) {
        for (auto &key : keys) {
            deleteKey(key);
        }
    }

    void printEvictions() {
        if (!evictionLog.empty()) {
            cout << "\"evictions\": [";
            for (size_t i = 0; i < evictionLog.size(); ++i) {
                cout << evictionLog[i];
                if (i != evictionLog.size() - 1) cout << ", ";
            }
            cout << "]\n";
            evictionLog.clear();
        }
    }

    void printOperations() {
        if (!operationLog.empty()) {
            cout << "\"operations\": [";
            for (size_t i = 0; i < operationLog.size(); ++i) {
                cout << operationLog[i];
                if (i != operationLog.size() - 1) cout << ", ";
            }
            cout << "]\n";
        }
    }

    void printStats() {
        cout << "{\n  \"total_keys\": " << store.size() 
             << ", \"expired_keys\": " << evictionLog.size()
             << ", \"evictions\": " << evictionLog.size()
             << "\n}\n";
    }

    void printStore() {
        cout << "{\n  \"results\": [\n";
        bool first = true;
        for (auto &p : store) {
            if (!first) cout << ",\n";
            first = false;
            cout << "    {\"key\": \"" << p.first << "\", \"value\": \"" << p.second.value << "\"}";
        }
        cout << "\n  ]\n}\n";
    }
};

void executeCommands(vector<vector<string>> &commands, InMemoryStore &store) {
    for (const auto &cmd : commands) {
        if (cmd[0] == "SET") {
            int ttl = (cmd.size() == 4) ? stoi(cmd[3]) : -1;
            store.set(cmd[1], cmd[2], ttl);
        } else if (cmd[0] == "GET") {
            cout << "{ \"command\": \"GET\", \"key\": \"" << cmd[1] << "\", \"value\": \"" << store.get(cmd[1]) << "\" }\n";
        } else if (cmd[0] == "DELETE") {
            cout << "{ \"command\": \"DELETE\", \"key\": \"" << cmd[1] << "\", \"status\": \"" << store.deleteKey(cmd[1]) << "\" }\n";
        } else if (cmd[0] == "CLEAR_ALL") {
            store.clearAll();
        } else if (cmd[0] == "EXISTS") {
            cout << "{ \"command\": \"EXISTS\", \"key\": \"" << cmd[1] << "\", \"exists\": " << (store.exists(cmd[1]) ? "true" : "false") << " }\n";
        }
    }
    store.purgeExpiredKeys();
    store.printEvictions();
    store.printOperations();
    store.printStats();
    store.printStore();
}

int startApp() {
    InMemoryStore store(3);
    vector<vector<string>> commands = {
        {"SET", "user1", "Alice", "5"},
        {"SET", "user2", "Bob"},
        {"EXISTS", "user1"},
        {"CLEAR_ALL"},
    };
    executeCommands(commands, store);
    return 0;
}
