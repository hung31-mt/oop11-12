package basicjava;
import java.util.*;

public class EulerCycle {
    private int N; // Số lượng nút (1..N)
    // Danh sách kề: Sẽ sử dụng LinkedList để dễ dàng loại bỏ cạnh
    private List<LinkedList<Integer>> adj;

    public EulerCycle(int N) {
        this.N = N;
        adj = new ArrayList<>(N + 1);
        for (int i = 0; i <= N; i++) {
            adj.add(new LinkedList<>());
        }
    }

    /**
     * Thêm cạnh vào đồ thị.
     * Lưu ý: Đối với Euler Cycle, đồ thị phải là vô hướng, nên thêm cạnh cả hai chiều.
     */
    public void addEdge(int u, int v) {
        adj.get(u).add(v);
        adj.get(v).add(u);
    }

    /**
     * Kiểm tra điều kiện Euler.
     * (Tất cả các nút phải có bậc chẵn, ngoại trừ 0 hoặc 2 nút có bậc lẻ cho Đường đi)
     */
    private boolean isEulerian() {
        // Chỉ kiểm tra điều kiện cho chu trình Euler: Tất cả đều bậc chẵn.
        int oddDegreeCount = 0;
        for (int i = 1; i <= N; i++) {
            if (adj.get(i).size() % 2 != 0) {
                oddDegreeCount++;
            }
        }
        return oddDegreeCount == 0;
    }

    /**
     * Thực thi thuật toán Hierholzer (biến thể dùng Stack/DFS)
     * @param startNode Nút bắt đầu (phải có bậc chẵn nếu là chu trình)
     * @return Chu trình Euler (List<Integer>)
     */
    public List<Integer> findEulerCycle(int startNode) {
        if (!isEulerian()) {
            System.err.println("Đồ thị không có Chu trình Euler (Kiểm tra điều kiện bậc chẵn).");
            return Collections.emptyList();
        }

        // STACK: Lưu trữ các đỉnh đang đi qua
        Stack<Integer> STACK = new Stack<>();

        // CE: Lưu trữ Chu trình Euler cuối cùng
        LinkedList<Integer> CE = new LinkedList<>();

        // Khởi tạo
        STACK.push(startNode);

        while (!STACK.isEmpty()) {
            int x = STACK.peek(); // x := top(STACK)

            // Kiểm tra Ke(x) <> 0 (Danh sách kề của x có còn cạnh nào chưa đi qua không)
            if (!adj.get(x).isEmpty()) {
                // y:= đỉnh đầu tiên trong danh sách Ke(x)
                int y = adj.get(x).getFirst();

                STACK.push(y); // STACK <= y;

                // Loại bỏ cạnh (x,y) khỏi đồ thị (Quan trọng!)
                // Loại bỏ x khỏi danh sách kề của y
                adj.get(y).remove((Integer) x);
                // Loại bỏ y khỏi danh sách kề của x
                adj.get(x).removeFirst();
            } else {
                // Đỉnh x bị kẹt (không còn cạnh kề nào)
                STACK.pop(); // x <= STACK; (Loại bỏ x khỏi STACK)
                CE.addFirst(x); // CE <= x; (Thêm x vào đầu chu trình Euler)
            }
        }

        // Sau khi kết thúc vòng lặp, CE là chu trình Euler hoàn chỉnh (nếu tồn tại)
        return CE;
    }

    // --- Phương thức main để kiểm tra ---
    public static void main(String[] args) {
        // Ví dụ: Đồ thị 6 nút có Chu trình Euler
        int N = 6;
        EulerCycle graph = new EulerCycle(N);

        // Các cạnh tạo thành một Chu trình Euler
        graph.addEdge(1, 2);
        graph.addEdge(2, 3);
        graph.addEdge(3, 4);
        graph.addEdge(4, 5);
        graph.addEdge(5, 6);
        graph.addEdge(6, 1);

        // Các cạnh bổ sung để vẫn giữ bậc chẵn
        graph.addEdge(1, 4);
        graph.addEdge(2, 5);
        graph.addEdge(3, 6);

        int startNode = 1;

        System.out.println("Kiểm tra điều kiện Euler: " + graph.isEulerian());

        List<Integer> cycle = graph.findEulerCycle(startNode);

        if (!cycle.isEmpty()) {
            System.out.println("\nChu trình Euler (bắt đầu từ " + startNode + "):");
            for (int i = 0; i < cycle.size(); i++) {
                System.out.print(cycle.get(i) + (i < cycle.size() - 1 ? " -> " : ""));
            }
            System.out.println();
        }
    }
}