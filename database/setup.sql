/* =====================================================================
   DSA BLOG - SETUP DATABASE (SQL SERVER)

   Chay file nay mot lan de khoi tao toan bo database va du lieu demo.

   CANH BAO:
   - Script se XOA database dsablog neu da ton tai.
   - Tat ca du lieu cu trong dsablog se mat.
   - Chi su dung cho moi truong development/demo.

   Cach chay:
   1. Mo file setup.sql bang SSMS.
   2. Ket noi dung SQL Server instance.
   3. Bam Execute (F5).

   Tai khoan demo:
   admin@example.com     / ChangeMe123!
   author1@example.com   / ChangeMe123!
   ...
   author8@example.com   / ChangeMe123!

   Tat ca tai khoan demo dung chung BCrypt hash cua ChangeMe123!
   ===================================================================== */

USE master;
GO

/* ---------- STEP 1: DROP VA TAO LAI DATABASE ---------- */
IF DB_ID(N'dsablog') IS NOT NULL
BEGIN
    ALTER DATABASE dsablog SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE dsablog;
END;
GO

CREATE DATABASE dsablog;
GO

USE dsablog;
GO

SET NOCOUNT ON;
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

/* ---------- STEP 2: TAO CAC BANG ---------- */

CREATE TABLE Users (
    id            INT IDENTITY(1,1) CONSTRAINT PK_Users PRIMARY KEY,
    email         NVARCHAR(255) NOT NULL CONSTRAINT UQ_Users_email UNIQUE,
    passwordHash  VARCHAR(100)  NOT NULL,
    name          NVARCHAR(100) NOT NULL,
    role          VARCHAR(10)   NOT NULL
                  CONSTRAINT CK_Users_role CHECK (role IN ('ADMIN', 'AUTHOR')),
    isEnabled     BIT           NOT NULL CONSTRAINT DF_Users_isEnabled DEFAULT 1,
    createdAt     DATETIME2(0)  NOT NULL CONSTRAINT DF_Users_createdAt DEFAULT SYSDATETIME()
);
GO

CREATE TABLE Category (
    id           INT IDENTITY(1,1) CONSTRAINT PK_Category PRIMARY KEY,
    name         NVARCHAR(50)  NOT NULL CONSTRAINT UQ_Category_name UNIQUE,
    description  NVARCHAR(250) NOT NULL CONSTRAINT DF_Category_description DEFAULT N''
);
GO

CREATE TABLE Post (
    id               INT IDENTITY(1,1) CONSTRAINT PK_Post PRIMARY KEY,
    authorId         INT           NOT NULL CONSTRAINT FK_Post_Users FOREIGN KEY REFERENCES Users(id),
    categoryId       INT           NOT NULL CONSTRAINT FK_Post_Category FOREIGN KEY REFERENCES Category(id),
    title            NVARCHAR(150) NOT NULL,
    content          NVARCHAR(MAX) NOT NULL,
    difficulty       VARCHAR(10)   NULL
                     CONSTRAINT CK_Post_difficulty CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD')),
    timeComplexity   NVARCHAR(50)  NULL,
    spaceComplexity  NVARCHAR(50)  NULL,
    problemUrl       NVARCHAR(500) NULL,
    isHidden         BIT           NOT NULL CONSTRAINT DF_Post_isHidden DEFAULT 0,
    viewCount        INT           NOT NULL CONSTRAINT DF_Post_viewCount DEFAULT 0,
    createdAt        DATETIME2(0)  NOT NULL CONSTRAINT DF_Post_createdAt DEFAULT SYSDATETIME()
);
GO

CREATE TABLE Comment (
    id         INT IDENTITY(1,1) CONSTRAINT PK_Comment PRIMARY KEY,
    postId     INT            NOT NULL CONSTRAINT FK_Comment_Post FOREIGN KEY REFERENCES Post(id),
    userId     INT            NOT NULL CONSTRAINT FK_Comment_Users FOREIGN KEY REFERENCES Users(id),
    content    NVARCHAR(2000) NOT NULL,
    isHidden   BIT            NOT NULL CONSTRAINT DF_Comment_isHidden DEFAULT 0,
    createdAt  DATETIME2(0)   NOT NULL CONSTRAINT DF_Comment_createdAt DEFAULT SYSDATETIME()
);
GO

/* ---------- STEP 3: TAO INDEX ---------- */
CREATE INDEX IX_Post_categoryId ON Post(categoryId);
CREATE INDEX IX_Post_authorId ON Post(authorId);
CREATE INDEX IX_Comment_postId ON Comment(postId);
GO

/* ---------- STEP 4: TAI KHOAN DEMO ---------- */
/* BCrypt hash cost 10 cua mat khau ChangeMe123! */
DECLARE @passwordHash VARCHAR(100) =
    '$2a$10$kvKcH69.3F3HOlTbMuaj5uIc0RF7/RHskmt/WJKNZHVggpF89iR7K';

INSERT INTO Users (email, passwordHash, name, role)
VALUES
(N'admin@example.com',   @passwordHash, N'Quản trị viên', 'ADMIN'),
(N'author1@example.com', @passwordHash, N'Nguyễn Minh Anh', 'AUTHOR'),
(N'author2@example.com', @passwordHash, N'Trần Quốc Bảo', 'AUTHOR'),
(N'author3@example.com', @passwordHash, N'Lê Hoàng Nam', 'AUTHOR'),
(N'author4@example.com', @passwordHash, N'Phạm Gia Huy', 'AUTHOR'),
(N'author5@example.com', @passwordHash, N'Võ Thảo Linh', 'AUTHOR'),
(N'author6@example.com', @passwordHash, N'Đặng Tuấn Kiệt', 'AUTHOR'),
(N'author7@example.com', @passwordHash, N'Bùi Khánh Vy', 'AUTHOR'),
(N'author8@example.com', @passwordHash, N'Ngô Đức Thành', 'AUTHOR');
GO

/* ---------- STEP 5: DANH MUC ---------- */
INSERT INTO Category (name, description)
VALUES
(N'Array', N'Mảng, chuỗi và các kỹ thuật duyệt mảng'),
(N'Linked List', N'Danh sách liên kết đơn, đôi và các thao tác trên node'),
(N'Tree', N'Cây nhị phân, cây tìm kiếm và các cách duyệt cây'),
(N'Graph', N'Đồ thị, BFS, DFS và các thuật toán đường đi'),
(N'Sorting', N'Các thuật toán sắp xếp và phân tích độ phức tạp'),
(N'Dynamic Programming', N'Quy hoạch động và tối ưu hóa bài toán'),
(N'Hash Table', N'HashMap, HashSet và kỹ thuật băm dữ liệu'),
(N'Stack & Queue', N'Ngăn xếp, hàng đợi và các ứng dụng'),
(N'Recursion & Backtracking', N'Đệ quy, quay lui và tìm kiếm trạng thái'),
(N'Greedy', N'Thuật toán tham lam'),
(N'Heap', N'Heap, Priority Queue và ứng dụng'),
(N'Trie', N'Cây tiền tố và xử lý chuỗi');
GO

/* ---------- STEP 6: BAI VIET GOC ---------- */
DECLARE @adminId INT = (SELECT id FROM Users WHERE email = N'admin@example.com');

INSERT INTO Post
(authorId, categoryId, title, content, difficulty, timeComplexity, spaceComplexity, problemUrl)
VALUES
(
 @adminId, (SELECT id FROM Category WHERE name=N'Array'),
 N'Two Sum: giải bằng HashMap',
 N'## Đề bài

Cho mảng số nguyên `nums` và số nguyên `target`. Hãy tìm hai chỉ số khác nhau sao cho tổng hai phần tử bằng `target`.

## Ý tưởng

Duyệt mảng một lần. Với mỗi phần tử, tính `need = target - nums[i]`. Nếu need đã xuất hiện trong HashMap thì tìm được đáp án; nếu chưa thì lưu giá trị và chỉ số hiện tại.

```java
public int[] twoSum(int[] nums, int target) {
    Map<Integer, Integer> seen = new HashMap<>();
    for (int i = 0; i < nums.length; i++) {
        int need = target - nums[i];
        if (seen.containsKey(need)) {
            return new int[]{seen.get(need), i};
        }
        seen.put(nums[i], i);
    }
    return new int[]{};
}
```

## Độ phức tạp

- Thời gian: O(n) trung bình.
- Không gian: O(n) cho HashMap.',
 'EASY', N'O(n)', N'O(n)', N'https://leetcode.com/problems/two-sum/'
),
(
 @adminId, (SELECT id FROM Category WHERE name=N'Sorting'),
 N'Bubble Sort: sắp xếp nổi bọt',
 N'## Ý tưởng

Duyệt mảng nhiều lượt. Mỗi lượt so sánh các cặp phần tử kề nhau và đổi chỗ nếu sai thứ tự. Sau mỗi lượt, phần tử lớn nhất còn lại sẽ về cuối mảng.

```java
public static void bubbleSort(int[] a) {
    int n = a.length;
    for (int i = 0; i < n - 1; i++) {
        boolean swapped = false;
        for (int j = 0; j < n - 1 - i; j++) {
            if (a[j] > a[j + 1]) {
                int tmp = a[j];
                a[j] = a[j + 1];
                a[j + 1] = tmp;
                swapped = true;
            }
        }
        if (!swapped) break;
    }
}
```

## Độ phức tạp

| Trường hợp | Thời gian |
|---|---|
| Tốt nhất | O(n) |
| Trung bình | O(n²) |
| Xấu nhất | O(n²) |

Không gian bổ sung: O(1).',
 'EASY', N'O(n²)', N'O(1)', NULL
),
(
 @adminId, (SELECT id FROM Category WHERE name=N'Linked List'),
 N'Đảo ngược danh sách liên kết đơn',
 N'## Đề bài

Cho head của một danh sách liên kết đơn. Hãy đảo ngược danh sách và trả về head mới.

## Ý tưởng

Dùng hai con trỏ prev và cur. Với mỗi node, lưu node kế tiếp, đảo con trỏ next về node trước đó rồi tiếp tục.

```java
public ListNode reverseList(ListNode head) {
    ListNode prev = null;
    ListNode cur = head;

    while (cur != null) {
        ListNode next = cur.next;
        cur.next = prev;
        prev = cur;
        cur = next;
    }

    return prev;
}
```

## Độ phức tạp

- Thời gian: O(n).
- Không gian: O(1).',
 'EASY', N'O(n)', N'O(1)', N'https://leetcode.com/problems/reverse-linked-list/'
);
GO

/* ---------- STEP 7: CAC BAI VIET DEMO BO SUNG ---------- */
INSERT INTO Post
(authorId, categoryId, title, content, difficulty,
 timeComplexity, spaceComplexity, problemUrl, isHidden, viewCount, createdAt)
SELECT
    u.id, c.id, v.title, v.content, v.difficulty,
    v.timeComplexity, v.spaceComplexity, v.problemUrl,
    v.isHidden, v.viewCount,
    DATEADD(DAY, -v.daysAgo, SYSDATETIME())
FROM (VALUES

-- ARRAY
(N'Trần Quốc Bảo', N'Array', N'Binary Search: tìm kiếm nhị phân',
 N'## Ý tưởng

Binary Search khai thác tính chất mảng đã sắp xếp để giảm phạm vi tìm kiếm sau mỗi bước.

```java
public int binarySearch(int[] a, int target) {
    int left = 0, right = a.length - 1;
    while (left <= right) {
        int mid = left + (right - left) / 2;
        if (a[mid] == target) return mid;
        if (a[mid] < target) left = mid + 1;
        else right = mid - 1;
    }
    return -1;
}
```

Time: O(log n), Space: O(1). Mảng đầu vào phải được sắp xếp.',
 'EASY', N'O(log n)', N'O(1)', N'https://leetcode.com/problems/binary-search/', 0, 1250, 2),

(N'Nguyễn Minh Anh', N'Array', N'Maximum Subarray: thuật toán Kadane',
 N'## Đề bài

Tìm tổng lớn nhất của một đoạn con liên tiếp trong mảng số nguyên.

## Ý tưởng

Kadane duy trì tổng tốt nhất kết thúc tại vị trí hiện tại và tổng lớn nhất toàn cục.

```java
public int maxSubArray(int[] nums) {
    int current = nums[0], best = nums[0];
    for (int i = 1; i < nums.length; i++) {
        current = Math.max(nums[i], current + nums[i]);
        best = Math.max(best, current);
    }
    return best;
}
```

Time: O(n), Space: O(1).',
 'MEDIUM', N'O(n)', N'O(1)', N'https://leetcode.com/problems/maximum-subarray/', 0, 980, 5),

(N'Lê Hoàng Nam', N'Array', N'Rotate Array: xoay mảng K vị trí',
 N'## Ý tưởng

Xoay mảng sang phải bằng ba lần đảo ngược: đảo toàn bộ mảng, đảo K phần tử đầu, rồi đảo phần còn lại.

```java
public void rotate(int[] nums, int k) {
    int n = nums.length;
    k %= n;
    reverse(nums, 0, n - 1);
    reverse(nums, 0, k - 1);
    reverse(nums, k, n - 1);
}
```

Time: O(n), Space: O(1).',
 'MEDIUM', N'O(n)', N'O(1)', N'https://leetcode.com/problems/rotate-array/', 0, 730, 9),

-- HASH TABLE
(N'Nguyễn Minh Anh', N'Hash Table', N'Valid Anagram: kiểm tra hai chuỗi hoán vị',
 N'## Ý tưởng

Đếm tần suất ký tự của hai chuỗi. Nếu mọi tần suất sau khi cộng chuỗi thứ nhất và trừ chuỗi thứ hai đều bằng 0 thì hai chuỗi là anagram.

```java
public boolean isAnagram(String s, String t) {
    if (s.length() != t.length()) return false;
    int[] count = new int[26];
    for (int i = 0; i < s.length(); i++) {
        count[s.charAt(i) - ''a'']++;
        count[t.charAt(i) - ''a'']--;
    }
    for (int x : count) if (x != 0) return false;
    return true;
}
```

Time: O(n), Space: O(1) với bảng chữ cái 26 ký tự.',
 'EASY', N'O(n)', N'O(1)', N'https://leetcode.com/problems/valid-anagram/', 0, 1450, 1),

(N'Phạm Gia Huy', N'Hash Table', N'Group Anagrams: nhóm các chuỗi đồng dạng',
 N'## Ý tưởng

Sắp xếp ký tự của mỗi chuỗi để tạo khóa. Các chuỗi có khóa giống nhau thuộc cùng một nhóm.

```java
Map<String, List<String>> groups = new HashMap<>();
for (String s : strs) {
    char[] chars = s.toCharArray();
    Arrays.sort(chars);
    String key = new String(chars);
    groups.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
}
```

Time: O(n * k log k), với k là độ dài chuỗi lớn nhất.',
 'MEDIUM', N'O(n * k log k)', N'O(n * k)', N'https://leetcode.com/problems/group-anagrams/', 0, 890, 4),

(N'Đặng Tuấn Kiệt', N'Hash Table', N'LRU Cache: thiết kế bộ nhớ đệm',
 N'## Bài toán

Thiết kế LRU Cache hỗ trợ get và put trong O(1).

## Ý tưởng

Kết hợp HashMap để tìm node nhanh và Doubly Linked List để quản lý thứ tự sử dụng. Node vừa truy cập được đưa lên đầu; khi vượt capacity thì xóa node cuối.

- get: O(1).
- put: O(1).
- Space: O(capacity).

Đây là bài tập thiết kế cấu trúc dữ liệu phổ biến.',
 'HARD', N'O(1)', N'O(capacity)', N'https://leetcode.com/problems/lru-cache/', 0, 2200, 12),

-- LINKED LIST
(N'Võ Thảo Linh', N'Linked List', N'Merge Two Sorted Lists',
 N'## Ý tưởng

Dùng dummy node để hợp nhất hai danh sách đã sắp xếp. Mỗi lần chọn node có giá trị nhỏ hơn và nối vào kết quả.

```java
public ListNode mergeTwoLists(ListNode a, ListNode b) {
    ListNode dummy = new ListNode(0);
    ListNode cur = dummy;
    while (a != null && b != null) {
        if (a.val <= b.val) {
            cur.next = a;
            a = a.next;
        } else {
            cur.next = b;
            b = b.next;
        }
        cur = cur.next;
    }
    cur.next = (a != null) ? a : b;
    return dummy.next;
}
```

Time: O(n + m), Space: O(1).',
 'EASY', N'O(n + m)', N'O(1)', N'https://leetcode.com/problems/merge-two-sorted-lists/', 0, 670, 7),

(N'Ngô Đức Thành', N'Linked List', N'Detect Cycle: phát hiện chu trình',
 N'## Ý tưởng

Floyd Tortoise and Hare dùng slow đi một node và fast đi hai node. Nếu hai con trỏ gặp nhau thì danh sách có chu trình.

```java
public boolean hasCycle(ListNode head) {
    ListNode slow = head, fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
        if (slow == fast) return true;
    }
    return false;
}
```

Time: O(n), Space: O(1).',
 'EASY', N'O(n)', N'O(1)', N'https://leetcode.com/problems/linked-list-cycle/', 0, 1120, 15),

(N'Bùi Khánh Vy', N'Linked List', N'Remove Nth Node From End',
 N'## Ý tưởng

Dùng hai con trỏ fast và slow. Di chuyển fast trước N bước, sau đó di chuyển đồng thời. Khi fast tới cuối, slow đứng ngay trước node cần xóa. Dummy node giúp xử lý trường hợp xóa node đầu.

Time: O(n), Space: O(1).',
 'MEDIUM', N'O(n)', N'O(1)', N'https://leetcode.com/problems/remove-nth-node-from-end-of-list/', 0, 540, 18),

-- TREE
(N'Trần Quốc Bảo', N'Tree', N'Binary Tree: ba phương pháp duyệt cây',
 N'## Tổng quan

- Preorder: Root -> Left -> Right.
- Inorder: Left -> Root -> Right.
- Postorder: Left -> Right -> Root.

```java
void inorder(TreeNode root) {
    if (root == null) return;
    inorder(root.left);
    System.out.println(root.val);
    inorder(root.right);
}
```

Inorder trên BST cho kết quả tăng dần. Time: O(n), Space: O(h).',
 'EASY', N'O(n)', N'O(h)', NULL, 0, 1850, 3),

(N'Phạm Gia Huy', N'Tree', N'Validate Binary Search Tree',
 N'## Ý tưởng

Không chỉ so sánh node với hai con trực tiếp. Cần đảm bảo toàn bộ cây con trái nhỏ hơn giới hạn trên và cây con phải lớn hơn giới hạn dưới.

```java
boolean valid(TreeNode node, long min, long max) {
    if (node == null) return true;
    if (node.val <= min || node.val >= max) return false;
    return valid(node.left, min, node.val)
        && valid(node.right, node.val, max);
}
```

Time: O(n), Space: O(h).',
 'MEDIUM', N'O(n)', N'O(h)', N'https://leetcode.com/problems/validate-binary-search-tree/', 0, 1330, 6),

(N'Đặng Tuấn Kiệt', N'Tree', N'Lowest Common Ancestor trong BST',
 N'## Ý tưởng

Nếu cả hai node nhỏ hơn root thì đi trái. Nếu cả hai lớn hơn root thì đi phải. Ngược lại root là tổ tiên chung thấp nhất.

```java
public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
    while (root != null) {
        if (p.val < root.val && q.val < root.val) root = root.left;
        else if (p.val > root.val && q.val > root.val) root = root.right;
        else return root;
    }
    return null;
}
```

Time: O(h), Space: O(1).',
 'MEDIUM', N'O(h)', N'O(1)', N'https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-search-tree/', 0, 960, 10),

-- GRAPH
(N'Ngô Đức Thành', N'Graph', N'BFS: duyệt đồ thị theo chiều rộng',
 N'## Ý tưởng

BFS dùng Queue để duyệt node theo từng lớp khoảng cách. Đánh dấu visited ngay khi đưa node vào Queue để tránh thêm trùng.

```java
void bfs(int start, List<List<Integer>> graph) {
    boolean[] visited = new boolean[graph.size()];
    Queue<Integer> q = new LinkedList<>();
    q.offer(start);
    visited[start] = true;
    while (!q.isEmpty()) {
        int u = q.poll();
        for (int v : graph.get(u)) {
            if (!visited[v]) {
                visited[v] = true;
                q.offer(v);
            }
        }
    }
}
```

Time: O(V + E), Space: O(V).',
 'MEDIUM', N'O(V + E)', N'O(V)', NULL, 0, 2100, 2),

(N'Nguyễn Minh Anh', N'Graph', N'DFS: duyệt đồ thị theo chiều sâu',
 N'## Ý tưởng

DFS đi sâu theo một nhánh trước khi quay lui. Có thể cài đặt bằng đệ quy hoặc Stack.

```java
void dfs(int u, boolean[] visited, List<List<Integer>> graph) {
    visited[u] = true;
    for (int v : graph.get(u)) {
        if (!visited[v]) dfs(v, visited, graph);
    }
}
```

Ứng dụng: kiểm tra liên thông, phát hiện chu trình, tìm thành phần liên thông. Time: O(V + E), Space: O(V).',
 'MEDIUM', N'O(V + E)', N'O(V)', NULL, 0, 1540, 8),

(N'Lê Hoàng Nam', N'Graph', N'Dijkstra: tìm đường đi ngắn nhất',
 N'## Bài toán

Tìm đường đi ngắn nhất từ một đỉnh nguồn trong đồ thị có trọng số không âm.

## Ý tưởng

Dijkstra dùng PriorityQueue để xử lý đỉnh có khoảng cách tạm thời nhỏ nhất. Khi tìm được đường đi tốt hơn, cập nhật khoảng cách.

```java
if (dist[u] + weight < dist[v]) {
    dist[v] = dist[u] + weight;
    pq.offer(new int[]{dist[v], v});
}
```

Time: O((V + E) log V), Space: O(V + E). Không áp dụng trực tiếp cho cạnh âm.',
 'HARD', N'O((V + E) log V)', N'O(V + E)', NULL, 0, 2450, 13),

-- SORTING
(N'Bùi Khánh Vy', N'Sorting', N'Merge Sort: sắp xếp trộn',
 N'## Ý tưởng

Merge Sort dùng Divide and Conquer: chia mảng thành hai nửa, sắp xếp từng nửa rồi trộn kết quả.

```java
void mergeSort(int[] a, int l, int r) {
    if (l >= r) return;
    int mid = l + (r - l) / 2;
    mergeSort(a, l, mid);
    mergeSort(a, mid + 1, r);
    merge(a, l, mid, r);
}
```

Best, Average, Worst: O(n log n). Space: O(n). Merge Sort ổn định.',
 'MEDIUM', N'O(n log n)', N'O(n)', NULL, 0, 1750, 4),

(N'Võ Thảo Linh', N'Sorting', N'Quick Sort: phân hoạch và sắp xếp',
 N'## Ý tưởng

Quick Sort chọn pivot, phân hoạch phần tử nhỏ hơn và lớn hơn pivot, sau đó sắp xếp đệ quy hai phần.

```java
void quickSort(int[] a, int low, int high) {
    if (low >= high) return;
    int pivot = partition(a, low, high);
    quickSort(a, low, pivot - 1);
    quickSort(a, pivot + 1, high);
}
```

Average: O(n log n), Worst: O(n²), Space trung bình: O(log n).',
 'MEDIUM', N'O(n log n) average', N'O(log n) average', NULL, 0, 1950, 11),

(N'Ngô Đức Thành', N'Sorting', N'Counting Sort: sắp xếp bằng đếm',
 N'## Ý tưởng

Counting Sort đếm số lần xuất hiện của từng giá trị, sau đó dùng mảng tần suất để xây dựng kết quả.

Phù hợp khi phạm vi giá trị nguyên không quá lớn so với số phần tử.

Time: O(n + k), Space: O(k), với k là phạm vi giá trị.',
 'EASY', N'O(n + k)', N'O(k)', NULL, 0, 610, 20),

-- DYNAMIC PROGRAMMING
(N'Phạm Gia Huy', N'Dynamic Programming', N'Climbing Stairs: quy hoạch động cơ bản',
 N'## Đề bài

Mỗi lần có thể leo 1 hoặc 2 bậc. Có bao nhiêu cách lên bậc n?

## Công thức

dp[i] = dp[i - 1] + dp[i - 2].

```java
public int climbStairs(int n) {
    if (n <= 2) return n;
    int a = 1, b = 2;
    for (int i = 3; i <= n; i++) {
        int c = a + b;
        a = b;
        b = c;
    }
    return b;
}
```

Time: O(n), Space: O(1).',
 'EASY', N'O(n)', N'O(1)', N'https://leetcode.com/problems/climbing-stairs/', 0, 1600, 3),

(N'Đặng Tuấn Kiệt', N'Dynamic Programming', N'Longest Increasing Subsequence',
 N'## Đề bài

Tìm độ dài dãy con tăng dài nhất trong mảng.

## Ý tưởng

dp[i] là độ dài LIS kết thúc tại i. Với mỗi i, xét các j trước đó; nếu nums[j] nhỏ hơn nums[i], có thể nối thêm phần tử.

```java
for (int i = 0; i < n; i++) {
    dp[i] = 1;
    for (int j = 0; j < i; j++) {
        if (nums[j] < nums[i])
            dp[i] = Math.max(dp[i], dp[j] + 1);
    }
}
```

Time: O(n²), Space: O(n). Có thể tối ưu xuống O(n log n).',
 'MEDIUM', N'O(n²)', N'O(n)', N'https://leetcode.com/problems/longest-increasing-subsequence/', 0, 1880, 7),

(N'Nguyễn Minh Anh', N'Dynamic Programming', N'0/1 Knapsack: bài toán cái túi',
 N'## Bài toán

Chọn các món đồ sao cho tổng trọng lượng không vượt sức chứa W và tổng giá trị lớn nhất.

## Công thức

dp[i][w] là giá trị tốt nhất khi xét i món đồ với sức chứa w.

Nếu món đồ vừa túi:
dp[i][w] = max(dp[i-1][w], value[i-1] + dp[i-1][w-weight[i-1]]).

Time: O(nW), Space: O(nW).',
 'HARD', N'O(nW)', N'O(nW)', NULL, 0, 2300, 16),

-- STACK & QUEUE
(N'Bùi Khánh Vy', N'Stack & Queue', N'Valid Parentheses: kiểm tra dấu ngoặc',
 N'## Ý tưởng

Dùng Stack lưu dấu ngoặc mở. Khi gặp dấu ngoặc đóng, kiểm tra phần tử trên cùng có tương ứng hay không.

```java
public boolean isValid(String s) {
    Stack<Character> stack = new Stack<>();
    for (char c : s.toCharArray()) {
        if (c == ''('' || c == ''['' || c == ''{'') stack.push(c);
        else {
            if (stack.isEmpty()) return false;
            char top = stack.pop();
            if (c == '')'' && top != ''('') return false;
            if (c == '']'' && top != ''['') return false;
            if (c == ''}'' && top != ''{'') return false;
        }
    }
    return stack.isEmpty();
}
```

Time: O(n), Space: O(n).',
 'EASY', N'O(n)', N'O(n)', N'https://leetcode.com/problems/valid-parentheses/', 0, 2700, 1),

(N'Trần Quốc Bảo', N'Stack & Queue', N'Implement Queue Using Two Stacks',
 N'## Ý tưởng

Dùng hai Stack: input nhận phần tử mới, output phục vụ thao tác lấy phần tử. Khi output rỗng, chuyển toàn bộ phần tử từ input sang output. Việc đảo thứ tự mô phỏng FIFO.

Time: O(1) amortized mỗi thao tác. Space: O(n).',
 'MEDIUM', N'O(1) amortized', N'O(n)', N'https://leetcode.com/problems/implement-queue-using-stacks/', 0, 920, 14),

-- RECURSION & BACKTRACKING
(N'Lê Hoàng Nam', N'Recursion & Backtracking', N'Generate Parentheses: sinh chuỗi ngoặc hợp lệ',
 N'## Ý tưởng

Dùng Backtracking để xây dựng chuỗi. Chỉ thêm ngoặc mở khi số ngoặc mở nhỏ hơn n; chỉ thêm ngoặc đóng khi số ngoặc đóng nhỏ hơn số ngoặc mở. Khi độ dài đạt 2n, lưu kết quả.

Time theo số lượng kết quả Catalan: O(4^n / sqrt(n)). Space: O(n) cho ngăn xếp đệ quy.',
 'MEDIUM', N'O(4^n / sqrt(n))', N'O(n)', N'https://leetcode.com/problems/generate-parentheses/', 0, 1180, 6),

(N'Võ Thảo Linh', N'Recursion & Backtracking', N'N-Queens: bài toán đặt hậu',
 N'## Đề bài

Đặt n quân hậu trên bàn cờ n x n sao cho không quân hậu nào ăn được quân hậu khác.

## Ý tưởng

Đặt từng quân hậu theo hàng. Kiểm tra trùng cột, đường chéo chính và đường chéo phụ. Nếu vị trí hợp lệ thì đi tiếp; nếu không có lời giải thì quay lui.

Bài toán luyện đệ quy, kiểm tra trạng thái và Backtracking.',
 'HARD', N'O(n!) upper bound', N'O(n)', N'https://leetcode.com/problems/n-queens/', 0, 1420, 17),

-- GREEDY
(N'Ngô Đức Thành', N'Greedy', N'Activity Selection: chọn hoạt động',
 N'## Bài toán

Cho các hoạt động có thời gian bắt đầu và kết thúc. Chọn số hoạt động lớn nhất không bị trùng thời gian.

## Ý tưởng

Sắp xếp theo thời gian kết thúc tăng dần. Lần lượt chọn hoạt động bắt đầu sau hoặc đúng thời điểm kết thúc của hoạt động đã chọn gần nhất.

Time: O(n log n) do sắp xếp. Space: O(1) nếu sắp xếp tại chỗ.',
 'MEDIUM', N'O(n log n)', N'O(1)', NULL, 0, 810, 19),

-- HEAP
(N'Phạm Gia Huy', N'Heap', N'Top K Frequent Elements',
 N'## Đề bài

Tìm K phần tử xuất hiện nhiều lần nhất trong mảng.

## Ý tưởng

Đếm tần suất bằng HashMap, sau đó dùng Min Heap kích thước K. Khi heap vượt K phần tử, loại bỏ phần tử có tần suất thấp nhất.

Time: O(n log k), Space: O(n).',
 'MEDIUM', N'O(n log k)', N'O(n)', N'https://leetcode.com/problems/top-k-frequent-elements/', 0, 1670, 5),

(N'Đặng Tuấn Kiệt', N'Heap', N'Kth Largest Element in an Array',
 N'## Đề bài

Tìm phần tử lớn thứ K trong mảng.

## Ý tưởng

Dùng Min Heap kích thước K. Thêm phần tử vào heap; nếu kích thước vượt K thì loại bỏ phần tử nhỏ nhất. Đỉnh heap cuối cùng là đáp án.

Time: O(n log k), Space: O(k). Quickselect có thời gian trung bình O(n).',
 'MEDIUM', N'O(n log k)', N'O(k)', N'https://leetcode.com/problems/kth-largest-element-in-an-array/', 0, 1050, 21),

-- TRIE
(N'Bùi Khánh Vy', N'Trie', N'Implement Trie: xây dựng cây tiền tố',
 N'## Trie là gì?

Trie là cấu trúc dữ liệu dạng cây dùng để lưu tập hợp chuỗi. Các chuỗi có chung tiền tố sẽ chia sẻ các node đầu tiên.

## Các thao tác

- insert: thêm từ.
- search: tìm từ chính xác.
- startsWith: kiểm tra tiền tố.

Với L là độ dài chuỗi, mỗi thao tác có thời gian O(L).',
 'MEDIUM', N'O(L)', N'O(L)', N'https://leetcode.com/problems/implement-trie-prefix-tree/', 0, 890, 23),

(N'Nguyễn Minh Anh', N'Trie', N'Word Search II: tìm nhiều từ trong bảng ký tự',
 N'## Đề bài

Cho bảng ký tự và danh sách từ. Tìm tất cả từ có thể tạo thành bằng cách di chuyển giữa các ô kề nhau.

## Ý tưởng

Kết hợp Trie và Backtracking: xây Trie từ danh sách từ, DFS từ từng ô, và dừng sớm khi tiền tố không tồn tại trong Trie.

Đây là bài toán nâng cao kết hợp cấu trúc dữ liệu và tìm kiếm trạng thái.',
 'HARD', NULL, NULL, N'https://leetcode.com/problems/word-search-ii/', 1, 310, 26)

) v(authorName, categoryName, title, content, difficulty,
    timeComplexity, spaceComplexity, problemUrl, isHidden, viewCount, daysAgo)
JOIN Users u ON u.name = v.authorName
JOIN Category c ON c.name = v.categoryName;
GO

/* ---------- STEP 8: BINH LUAN DEMO ---------- */
/* Moi bai viet co 3 binh luan tu cac tai khoan khac nhau. */
INSERT INTO Comment (postId, userId, content, isHidden, createdAt)
SELECT
    p.id,
    u.id,
    v.content,
    0,
    DATEADD(DAY, -v.daysAgo, p.createdAt)
FROM Post p
CROSS JOIN (VALUES
    (N'author2@example.com', N'Bài viết giải thích rất dễ hiểu. Mình đã nắm được ý tưởng chính!', 1),
    (N'author4@example.com', N'Có thể bổ sung thêm một ví dụ chạy thử để dễ hình dung hơn không?', 2),
    (N'author6@example.com', N'Cảm ơn tác giả. Phần phân tích độ phức tạp rất hữu ích.', 3)
) v(email, content, daysAgo)
JOIN Users u ON u.email = v.email;
GO

/* ---------- STEP 9: BINH LUAN AN DE TEST QUAN TRI ---------- */
INSERT INTO Comment (postId, userId, content, isHidden)
SELECT
    p.id,
    u.id,
    N'Bình luận demo được ẩn để kiểm tra chức năng quản trị.',
    1
FROM Post p
JOIN Users u ON u.email = N'author8@example.com'
WHERE p.title IN (
    N'Binary Search: tìm kiếm nhị phân',
    N'Dijkstra: tìm đường đi ngắn nhất',
    N'LRU Cache: thiết kế bộ nhớ đệm'
);
GO

/* ---------- STEP 10: THONG KE VA KIEM TRA ---------- */
SELECT
    (SELECT COUNT(*) FROM Users) AS TotalUsers,
    (SELECT COUNT(*) FROM Category) AS TotalCategories,
    (SELECT COUNT(*) FROM Post) AS TotalPosts,
    (SELECT COUNT(*) FROM Comment) AS TotalComments;

SELECT
    c.name AS Category,
    COUNT(p.id) AS TotalPosts
FROM Category c
LEFT JOIN Post p ON p.categoryId = c.id
GROUP BY c.name
ORDER BY c.name;

SELECT
    u.name AS Author,
    COUNT(p.id) AS TotalPosts
FROM Users u
LEFT JOIN Post p ON p.authorId = u.id
GROUP BY u.name
ORDER BY TotalPosts DESC, u.name;

SELECT difficulty, COUNT(*) AS TotalPosts
FROM Post
GROUP BY difficulty;

SELECT isHidden, COUNT(*) AS TotalPosts
FROM Post
GROUP BY isHidden;

SELECT isHidden, COUNT(*) AS TotalComments
FROM Comment
GROUP BY isHidden;
GO

PRINT N'DSA Blog database setup completed successfully.';
GO
