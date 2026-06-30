package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicDocument
import com.example.data.DocumentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DocumentViewModel(private val repository: DocumentRepository) : ViewModel() {

    // Filter and UI State
    val selectedSemester = MutableStateFlow(2) // Default is Semester 2!
    val selectedCategory = MutableStateFlow("all") // all, pdf, photo, ppt
    val searchQuery = MutableStateFlow("")
    val selectedDocument = MutableStateFlow<AcademicDocument?>(null)
    val isUploading = MutableStateFlow(false)
    val isSyncing = MutableStateFlow(false)

    // Main Documents Flow
    val documents: StateFlow<List<AcademicDocument>> = combine(
        selectedSemester,
        selectedCategory,
        searchQuery
    ) { semester, category, query ->
        Triple(semester, category, query)
    }.flatMapLatest { (semester, category, query) ->
        if (query.isNotBlank()) {
            repository.searchDocuments(query)
        } else {
            repository.getDocumentsBySemester(semester)
        }
    }.combine(selectedCategory) { list, category ->
        if (category == "all") {
            list
        } else {
            list.filter { it.fileType.equals(category, ignoreCase = true) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        // Populate standard student resources if none exist
        viewModelScope.launch {
            repository.allDocuments.collect { list ->
                if (list.isEmpty()) {
                    prepopulateData()
                }
            }
        }
    }

    private suspend fun prepopulateData() {
        val sampleDocs = listOf(
            AcademicDocument(
                title = "AI Lec 1: State Space Search",
                courseName = "Intro to AI",
                fileType = "pdf",
                semester = 2,
                sizeKB = 1240,
                description = "Complete introduction to DFS, BFS, A* Search and Heuristics with Python examples.",
                contentNote = """
                    === ARIF.EDU AI HUB - LECTURE NOTES ===
                    Course: Intro to Artificial Intelligence (BSCS-AI)
                    Subject: State Space Search & Heuristics
                    
                    Heuristic Search (A*):
                    f(n) = g(n) + h(n)
                    where:
                    - g(n) is the cost from the start node to node n
                    - h(n) is the estimated cost from node n to the goal
                    
                    Optimality Condition: h(n) must be ADMISSIBLE (never overestimates the true cost).
                    
                    Python Code Implementation:
                    ```python
                    import heapq
                    
                    def a_star(start, goal, h_func):
                        open_list = [(h_func(start), 0, start, [start])]
                        visited = set()
                        while open_list:
                            estimated_cost, cost, current, path = heapq.heappop(open_list)
                            if current == goal:
                                return path
                            if current in visited:
                                continue
                            visited.add(current)
                            for neighbor, step_cost in get_neighbors(current):
                                if neighbor not in visited:
                                    g_val = cost + step_cost
                                    f_val = g_val + h_func(neighbor)
                                    heapq.heappush(open_list, (f_val, g_val, neighbor, path + [neighbor]))
                        return None
                    ```
                    === Keep Learning, Keep Growing! ===
                """.trimIndent()
            ),
            AcademicDocument(
                title = "AVL Tree Rotations Cheat Sheet",
                courseName = "Data Structures & Algorithms",
                fileType = "ppt",
                semester = 2,
                sizeKB = 4120,
                description = "Graphic slideshow showing Left-Left, Right-Right, Left-Right, and Right-Left node balance rotations in Self-Balancing Trees.",
                contentNote = """
                    SLIDE 1: What is an AVL Tree?
                    - Self-balancing Binary Search Tree.
                    - Balance Factor (BF) = Height(Left_Subtree) - Height(Right_Subtree).
                    - BF must be in {-1, 0, +1} for every node.
                    
                    SLIDE 2: Left-Left (LL) Rotation (Single Right Rotation)
                    - Triggered when child is heavy on left-left.
                    ```
                        5 (BF=+2)               4
                       /                       / \
                      4 (BF=+1)     ==>       3   5
                     /
                    3 (BF=0)
                    ```
                    
                    SLIDE 3: Left-Right (LR) Rotation (Double Rotation)
                    - Step A: Left rotation on sub-child.
                    - Step B: Right rotation on parent node.
                    
                    SLIDE 4: Time Complexity
                    - Search: O(log N)
                    - Insertion: O(log N)
                    - Deletion: O(log N)
                """.trimIndent()
            ),
            AcademicDocument(
                title = "Matrices and Linear Transformations",
                courseName = "Multivariable Calculus & Linear Algebra",
                fileType = "photo",
                semester = 2,
                sizeKB = 2150,
                description = "Reference diagram detailing vector projection, eigenvalues, and eigenvectors.",
                contentNote = """
                    DIAGRAM EXPLANATION:
                    Equation: A * v = λ * v
                    where:
                    - A is an n x n transformation matrix
                    - v is the non-zero Eigenvector
                    - λ is the Eigenvalue scalar
                    
                    Projection of u onto v:
                    proj_v(u) = ( (u · v) / ||v||² ) * v
                    
                    Rotation Matrix R(θ) in 2D space:
                    [ cos(θ)   -sin(θ) ]
                    [ sin(θ)    cos(θ) ]
                """.trimIndent()
            ),
            AcademicDocument(
                title = "OOP Lab 3: Inheritance & Polymorphism",
                courseName = "Object Oriented Programming",
                fileType = "pdf",
                semester = 2,
                sizeKB = 920,
                description = "Practical guide on Interface implementation, base/derived classes, override rules, and memory layout in C++.",
                contentNote = """
                    === LAB ACTIVITY HANDOUT ===
                    Course: OOP in BSCS
                    Core Concept: Runtime Polymorphism
                    
                    C++ Sample Solution:
                    ```cpp
                    #include <iostream>
                    using namespace std;
                    
                    class AIModule {
                    public:
                        virtual void process() {
                            cout << "Executing default data pipeline..." << endl;
                        }
                    };
                    
                    class NeuralNetModule : public AIModule {
                    public:
                        void process() override {
                            cout << "Running Forward Propagation on PyTorch..." << endl;
                        }
                    };
                    
                    int main() {
                        AIModule* ai = new NeuralNetModule();
                        ai->process(); // Outputs NeuralNetModule message
                        delete ai;
                        return 0;
                    }
                    ```
                """.trimIndent()
            ),
            AcademicDocument(
                title = "Graph Theory & Euler Paths",
                courseName = "Discrete Structures",
                fileType = "photo",
                semester = 2,
                sizeKB = 1840,
                description = "Hand-drawn blueprint detailing Königsberg Bridge problem, Hamiltonian cycles, and vertex degrees.",
                contentNote = """
                    Königsberg Bridge Graph:
                    - Vertices represent landmasses (4 vertices).
                    - Edges represent bridges (7 edges).
                    - An Euler Path is possible if and only if exactly 0 or 2 vertices have an ODD degree.
                    - Since all 4 vertices have odd degrees (3, 3, 3, 5), no Eulerian path exists!
                    
                    Degree Sum Formula (Handshaking Lemma):
                    Σ deg(v) = 2 * |E|
                """.trimIndent()
            ),
            AcademicDocument(
                title = "Discrete Mathematics Logic Gates",
                courseName = "Discrete Structures",
                fileType = "pdf",
                semester = 1,
                sizeKB = 850,
                description = "Logic tables, propositional logic rules, Karnaugh maps and truth proofs.",
                contentNote = "Semester 1 archives for review. Logical implication representation: p -> q leads directly to ~p v q."
            )
        )

        sampleDocs.forEach { document ->
            repository.insert(document)
        }
    }

    fun addDocument(title: String, course: String, fileType: String, description: String, note: String, isSynced: Boolean = false) {
        viewModelScope.launch {
            val size = (100..5000).random()
            val newDoc = AcademicDocument(
                title = title,
                courseName = course,
                fileType = fileType.lowercase(),
                semester = selectedSemester.value,
                sizeKB = size,
                description = description,
                contentNote = note,
                isSynced = isSynced
            )
            repository.insert(newDoc)
        }
    }

    fun syncAll() {
        viewModelScope.launch {
            isSyncing.value = true
            // Simulate networking Cloud Sync for student
            kotlinx.coroutines.delay(1800)
            documents.value.forEach { doc ->
                if (!doc.isSynced) {
                    repository.updateSyncStatus(doc.id, true)
                }
            }
            isSyncing.value = false
        }
    }

    fun deleteDocument(doc: AcademicDocument) {
        viewModelScope.launch {
            repository.delete(doc)
            if (selectedDocument.value?.id == doc.id) {
                selectedDocument.value = null
            }
        }
    }
}
