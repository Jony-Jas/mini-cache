# MINI CACHE

## Functional Requirements
1. Basic Operations
get(key)
Return value if present
Else return -1 / null
put(key, value)
Insert or update value
If capacity exceeded → evict
2. Capacity Constraint
Cache has a fixed size capacity
When full:
LRU → remove least recently used
LFU → remove least frequently used
3. Update Behavior
If key already exists:
Update value
Update usage metadata:
LRU → move to most recent
LFU → increase frequency
4. Time Complexity (VERY IMPORTANT)
get() → O(1)
put() → O(1)

👉 If you miss this, design is considered incorrect.

5. Eviction Policy
- LRU
Remove the key that was least recently accessed
- LFU
Remove the key with lowest access frequency
If tie:
Remove least recently used among them
⚠️ Edge Cases (must handle)
Capacity = 0
Re-inserting same key
All keys same frequency (LFU tie)
Frequent updates on same key
Large number of operations

## 🧠 Non-Functional Requirements (LLD depth)
1. Performance
Strict O(1)
No iteration during eviction
2. Memory
Avoid unnecessary objects
Optimize node reuse if possible
3. Scalability (discussion point)
What if cache grows?
What if distributed?

## 🔥 Bonus Requirements (to level up)

If you want SDE-2 level, add:

1. Thread Safety
Multiple threads accessing cache
2. Expiry (TTL)
Keys expire after time
3. Metrics
Hit rate / miss rate
4. Pluggable Eviction Policy
EvictionPolicy policy = new LRUPolicy();