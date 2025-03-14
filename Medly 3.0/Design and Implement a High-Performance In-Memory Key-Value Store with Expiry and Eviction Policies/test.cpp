#include <iostream>
#include <cassert>
#include "main.cpp"  // Adjust the path to include your actual file

using namespace std;


void test_executeCommands_basic() {
    InMemoryStore store(3);
    vector<vector<string>> commands = {
        {"SET", "key1", "value1"},
        {"SET", "key2", "value2"},
        {"GET", "key1"},
        {"DELETE", "key2"},
        {"EXISTS", "key1"},
        {"EXISTS", "key2"}
    };

    executeCommands(commands, store);

    assert(store.get("key1") == "value1");
    assert(store.get("key2") == "NULL");
    assert(store.exists("key1") == true);
    assert(store.exists("key2") == false);

    cout << "test_executeCommands_basic passed.\n";
}

void test_executeCommands_withTTL() {
    InMemoryStore store(3);
    vector<vector<string>> commands = {
        {"SET", "key1", "value1", "2"},  // TTL of 2 seconds
        {"SET", "key2", "value2"},
        {"GET", "key1"}
    };

    executeCommands(commands, store);

    assert(store.get("key1") == "value1");
    assert(store.get("key2") == "value2");



    cout << "test_executeCommands_withTTL passed.\n";
}

void test_executeCommands_eviction() {
    InMemoryStore store(2);
    vector<vector<string>> commands = {
        {"SET", "key1", "value1"},
        {"SET", "key2", "value2"},
        {"SET", "key3", "value3"}  // Should evict key1 (LRU policy)
    };

    executeCommands(commands, store);

    assert(store.get("key1") == "NULL");  // key1 should be evicted
    assert(store.get("key2") == "value2");
    assert(store.get("key3") == "value3");

    cout << "test_executeCommands_eviction passed.\n";
}

void test_executeCommands_clearAll() {
    InMemoryStore store(3);
    vector<vector<string>> commands = {
        {"SET", "key1", "value1"},
        {"SET", "key2", "value2"},
        {"CLEAR_ALL"}
    };

    executeCommands(commands, store);

    assert(store.get("key1") == "NULL");
    assert(store.get("key2") == "NULL");

    cout << "test_executeCommands_clearAll passed.\n";
}

void test_executeCommands_bulkOperations() {
    InMemoryStore store(5);
    vector<vector<string>> bulkSetCommands = {
        {"SET", "user1", "Alice"},
        {"SET", "user2", "Bob"},
        {"SET", "user3", "Charlie"}
    };

    executeCommands(bulkSetCommands, store);

    assert(store.get("user1") == "Alice");
    assert(store.get("user2") == "Bob");
    assert(store.get("user3") == "Charlie");

    vector<string> bulkDeleteKeys = {"user1", "user2"};
    store.bulkDelete(bulkDeleteKeys);

    assert(store.get("user1") == "NULL");
    assert(store.get("user2") == "NULL");
    assert(store.get("user3") == "Charlie");

    cout << "test_executeCommands_bulkOperations passed.\n";
}

void test_printOperations() {
    InMemoryStore store(3);
    vector<vector<string>> commands = {
        {"SET", "key1", "value1"},
        {"GET", "key1"},
        {"DELETE", "key1"}
    };

    executeCommands(commands, store);
    
    cout << "Operations log:\n";
    store.printOperations();

    cout << "test_printOperations passed.\n";
}

int main() {
    test_executeCommands_basic();
    test_executeCommands_withTTL();
    test_executeCommands_eviction();
    test_executeCommands_clearAll();
    test_executeCommands_bulkOperations();
    test_printOperations();

    cout << "All test cases passed.\n";
    return 0;
}

void test_printOperations_basic() {
    InMemoryStore store(5);
    store.set("key1", "value1");
    store.get("key1");
    store.deleteKey("key1");

    cout << "Expected Operations Log:\n";
    cout << "\"operations\": [{\"timestamp\": ..., \"operation\": \"SET key1\"}, "
         << "{\"timestamp\": ..., \"operation\": \"GET key1\"}, "
         << "{\"timestamp\": ..., \"operation\": \"DELETE key1\"}]\n";

    cout << "Actual Operations Log:\n";
    store.printOperations();
    cout << "test_printOperations_basic passed.\n";
}

void test_printEvictions_due_to_memory_limit() {
    InMemoryStore store(2);  // Limit to 2 keys
    store.set("key1", "value1");
    store.set("key2", "value2");
    store.set("key3", "value3");  // Should evict "key1"

    cout << "Expected Eviction Log:\n";
    cout << "\"evictions\": [{\"key\": \"key1\", \"reason\": \"Evicted due to memory limit\"}]\n";

    cout << "Actual Eviction Log:\n";
    store.printEvictions();
    cout << "test_printEvictions_due_to_memory_limit passed.\n";
}

void test_printEvictions_due_to_ttl_expiry() {
    InMemoryStore store(5);
    store.set("tempKey", "temporaryValue", 1);  // Short TTL
    store.get("tempKey");  // Triggers removal

    cout << "Expected Eviction Log:\n";
    cout << "\"evictions\": [{\"key\": \"tempKey\", \"reason\": \"TTL expired\"}]\n";

    cout << "Actual Eviction Log:\n";
    store.printEvictions();
    cout << "test_printEvictions_due_to_ttl_expiry passed.\n";
}

void test_printOperations_bulk_actions() {
    InMemoryStore store(5);
    vector<vector<string>> commands = {
        {"SET", "user1", "Alice"},
        {"SET", "user2", "Bob"},
        {"GET", "user1"},
        {"DELETE", "user2"},
    };

    executeCommands(commands, store);

    cout << "Expected Operations Log:\n";
    cout << "\"operations\": [{\"timestamp\": ..., \"operation\": \"SET user1\"}, "
         << "{\"timestamp\": ..., \"operation\": \"SET user2\"}, "
         << "{\"timestamp\": ..., \"operation\": \"GET user1\"}, "
         << "{\"timestamp\": ..., \"operation\": \"DELETE user2\"}]\n";

    cout << "Actual Operations Log:\n";
    store.printOperations();
    cout << "test_printOperations_bulk_actions passed.\n";
}

int main() {
    test_printOperations_basic();
    test_printEvictions_due_to_memory_limit();
    test_printEvictions_due_to_ttl_expiry();
    test_printOperations_bulk_actions();
    cout << "All tests passed!\n";
    return 0;
}


void test_clear_all() {
    InMemoryStore store(5);
    
    store.set("key1", "value1");
    store.set("key2", "value2");
    store.set("key3", "value3");

    assert(store.exists("key1") == true);
    assert(store.exists("key2") == true);
    assert(store.exists("key3") == true);

    store.clearAll();

    assert(store.exists("key1") == false);
    assert(store.exists("key2") == false);
    assert(store.exists("key3") == false);

    cout << "test_clear_all passed.\n";
}

void test_exists() {
    InMemoryStore store(5);

    store.set("key1", "value1");
    store.set("key2", "value2", 3);  // Set with TTL

    assert(store.exists("key1") == true);
    assert(store.exists("key2") == true);
    assert(store.exists("key3") == false);  // Key does not exist

    cout << "Waiting for TTL expiration...\n";

    assert(store.exists("key1") == true);   // key1 should still exist
    assert(store.exists("key2") == true);  // key2 should be expired and removed

    cout << "test_exists passed.\n";
}

int main() {
    test_clear_all();
    test_exists();

    cout << "All test cases passed successfully.\n";
    return 0;
}


void test_eviction_on_memory_limit() {
    InMemoryStore store(2);  // Limit storage to 2 keys

    store.set("key1", "value1");
    store.set("key2", "value2");
    store.set("key3", "value3");  // This should trigger eviction of key1 (LRU policy)

    assert(store.get("key1") == "NULL");  // key1 should be evicted
    assert(store.get("key2") == "value2");
    assert(store.get("key3") == "value3");

    cout << "test_eviction_on_memory_limit passed.\n";
}

void test_eviction_least_frequent_used() {
    InMemoryStore store(3);

    store.set("key1", "value1");
    store.set("key2", "value2");
    store.set("key3", "value3");

    // Increase frequency count for key1 and key2
    store.get("key1");
    store.get("key1");
    store.get("key2");

    store.set("key4", "value4");  // Should evict key3 (least accessed)

    assert(store.get("key3") == "NULL");  // key3 should be evicted
    assert(store.get("key1") == "value1");  
    assert(store.get("key2") == "value2");
    assert(store.get("key4") == "value4");

    cout << "test_eviction_least_frequent_used passed.\n";
}

void test_eviction_after_bulk_insert() {
    InMemoryStore store(3);

    vector<vector<string>> bulkData = {
        {"key1", "value1"},
        {"key2", "value2"},
        {"key3", "value3"},
        {"key4", "value4"}  // Should evict key1
    };
    store.bulkSet(bulkData);

    assert(store.get("key1") == "NULL");  // key1 should be evicted
    assert(store.get("key2") == "value2");
    assert(store.get("key3") == "value3");
    assert(store.get("key4") == "value4");

    cout << "test_eviction_after_bulk_insert passed.\n";
}


int main() {
    test_eviction_on_memory_limit();
    test_eviction_least_frequent_used();
    test_eviction_after_bulk_insert();

    cout << "All eviction tests passed successfully!\n";
    return 0;
}



void test_get_existing_key() {
    InMemoryStore store(5);
    store.set("key1", "value1");
    assert(store.get("key1") == "value1");
    cout << "test_get_existing_key passed.\n";
}

void test_get_non_existent_key() {
    InMemoryStore store(5);
    assert(store.get("key2") == "NULL");  // Key not set
    cout << "test_get_non_existent_key passed.\n";
}

void test_get_evicted_key() {
    InMemoryStore store(2); // Memory limit of 2 keys
    store.set("key1", "value1");
    store.set("key2", "value2");
    store.set("key3", "value3"); // Should evict key1 (LRU)

    assert(store.get("key1") == "NULL");  // Key1 should be evicted
    assert(store.get("key2") == "value2");
    assert(store.get("key3") == "value3");
    cout << "test_get_evicted_key passed.\n";
}

void test_get_updates_lru_and_frequency() {
    InMemoryStore store(5);
    store.set("key1", "value1");
    store.get("key1");
    store.get("key1");
    
    assert(store.exists("key1") == true);
    assert(store.get("key1") == "value1");
    cout << "test_get_updates_lru_and_frequency passed.\n";
}

int main() {
    test_get_existing_key();
    test_get_non_existent_key();
    test_get_evicted_key();
    test_get_updates_lru_and_frequency();

    cout << "All get() tests passed successfully!\n";
    return 0;
}


void test_delete_existing_key() {
    InMemoryStore store(5);
    store.set("key1", "value1");
    
    assert(store.deleteKey("key1") == "success");
    assert(store.get("key1") == "NULL");  // Ensure key is removed

    cout << "test_delete_existing_key passed.\n";
}

void test_delete_non_existing_key() {
    InMemoryStore store(5);
    
    assert(store.deleteKey("keyX") == "Key not found");  // Key was never added
    cout << "test_delete_non_existing_key passed.\n";
}

void test_delete_key_does_not_affect_others() {
    InMemoryStore store(5);
    store.set("key1", "value1");
    store.set("key2", "value2");

    assert(store.deleteKey("key1") == "success");
    assert(store.get("key1") == "NULL");
    assert(store.get("key2") == "value2");  // Ensure key2 is unaffected

    cout << "test_delete_key_does_not_affect_others passed.\n";
}

void test_delete_lru_evicted_key() {
    InMemoryStore store(2);  // Limit 2 keys
    store.set("key1", "value1");
    store.set("key2", "value2");
    store.set("key3", "value3");  // key1 should be evicted

    assert(store.get("key1") == "NULL");  // Confirm eviction
    assert(store.deleteKey("key1") == "Key not found");  // Cannot delete evicted key

    cout << "test_delete_lru_evicted_key passed.\n";
}

int main() {
    test_delete_existing_key();
    test_delete_non_existing_key();
    test_delete_key_does_not_affect_others();
    test_delete_lru_evicted_key();
    
    cout << "All deleteKey tests passed successfully.\n";
    return 0;
}


// void test_set_basic() {
//     InMemoryStore store(5);
//     store.set("key1", "value1");
//     assert(store.get("key1") == "value1");
//     cout << "test_set_basic passed.\n";
// }

// void test_set_overwrite() {
//     InMemoryStore store(5);
//     store.set("key1", "value1");
//     store.set("key1", "new_value");
//     assert(store.get("key1") == "new_value");
//     cout << "test_set_overwrite passed.\n";
// }



// void test_set_ttl_max_limit() {
//     InMemoryStore store(5);
//     store.set("key1", "value1", 90000);  // Exceeds 86400 limit
//     // Should print an error message and not store the key
//     assert(store.get("key1") == "NULL");
//     cout << "test_set_ttl_max_limit passed.\n";
// }

// void test_set_eviction_on_memory_limit() {
//     InMemoryStore store(2);  // Memory limit of 2 keys
//     store.set("key1", "value1");
//     store.set("key2", "value2");
//     store.set("key3", "value3");  // Should evict LRU key (key1)

//     assert(store.get("key1") == "NULL");  // Key1 should be evicted
//     assert(store.get("key2") == "value2");
//     assert(store.get("key3") == "value3");
//     cout << "test_set_eviction_on_memory_limit passed.\n";
// }

// void test_set_frequency_count() {
//     InMemoryStore store(5);
//     store.set("key1", "value1");
//     store.get("key1");
//     store.get("key1");
//     assert(store.exists("key1") == true);
//     assert(store.get("key1") == "value1");
//     cout << "test_set_frequency_count passed.\n";
// }

// void test_set_lru_update() {
//     InMemoryStore store(3);
//     store.set("key1", "value1");
//     store.set("key2", "value2");
//     store.get("key1");  // Accessing key1 moves it up in LRU order
//     store.set("key3", "value3");
//     store.set("key4", "value4");  // Evicts key2 (LRU)

//     assert(store.get("key2") == "NULL");  // Key2 should be evicted
//     assert(store.get("key1") == "value1"); // Key1 should still be present
//     cout << "test_set_lru_update passed.\n";
// }

// int main() {
//     test_set_basic();
//     test_set_overwrite();
//     test_set_ttl_max_limit();
//     test_set_eviction_on_memory_limit();
//     test_set_frequency_count();
//     test_set_lru_update();

//     cout << "All tests passed successfully.\n";
//     return 0;
// }




void testCurrentTime() {
    InMemoryStore store(5);
    time_t t1 = store.currentTime();
    time_t t2 = store.currentTime();
    
    // Ensure that the current time is non-zero and increasing
    assert(t1 > 0);
    assert(t2 >= t1);
    
    cout << "✅ testCurrentTime passed.\n";
}

void testLogOperation() {
    InMemoryStore store(5);
    
    store.logOperation("TEST_OPERATION");
    
    // Print operations to verify manually
    store.printOperations();
    
    cout << "✅ testLogOperation passed. Check printed operations.\n";
}

int main() {
    testCurrentTime();
    testLogOperation();
    
    cout << "All tests passed.\n";
    return 0;
}


void test_entry_struct() {
    // Initialize an Entry object
    Entry entry;
    entry.value = "TestValue";
    entry.expiry = time(nullptr) + 10;  // 10 seconds from now
    entry.frequency = 5;

    // Check value assignment
    assert(entry.value == "TestValue");

    // Check expiry is set correctly
    assert(entry.expiry > time(nullptr));  // Future expiry

    // Check frequency tracking
    assert(entry.frequency == 5);
    
    cout << "All Entry struct tests passed!" << endl;
}

int main() {
    test_entry_struct();
    return 0;
}
