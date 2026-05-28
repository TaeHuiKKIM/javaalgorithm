import java.util.*;

public class Main {
	static final int INF = 0xFFFF; // 문제에서 주어진 0xFFFF (65535)
	static int N;
	static int[][] W;

	// 교재(Algorithm 6.3)에 따른 정확한 Bound 계산 로직
	static int getBound(List<Integer> path) {
		int bound = 0;
		int k = path.size();

		for (int i = 1; i <= N; i++) {
			int min_w = INF;
			int idx = path.indexOf(i);

			// 1. i가 경로 상의 중간 노드 (마지막 노드 제외)
			if (idx >= 0 && idx < k - 1) {
				int next_node = path.get(idx + 1);
				min_w = W[i][next_node];
			}
			// 2. i가 경로 상의 마지막 노드
			else if (idx == k - 1) {
				for (int j = 1; j <= N; j++) {
					if (i == j) continue;
					// 마지막 노드에서는 아직 방문하지 않은 노드로만 갈 수 있음
					// (출발점 1을 포함하여, 이미 방문한 노드들로는 못 감)
					if (path.contains(j)) continue;
					min_w = Math.min(min_w, W[i][j]);
				}
			}
			// 3. i가 미방문 노드
			else {
				for (int j = 1; j <= N; j++) {
					if (i == j) continue;
					// 미방문 노드에서는 1번(출발점) 또는 다른 미방문 노드로만 갈 수 있음
					// (즉, 1번을 제외한 경로상의 방문 노드로는 들어갈 수 없음)
					if (j != 1 && path.contains(j)) continue;
					min_w = Math.min(min_w, W[i][j]);
				}
			}

			if (min_w >= INF) return INF; // 갈 수 있는 경로가 없다면 유망하지 않음
			bound += min_w;
		}
		return bound;
	}

	static void printNode(Node u) {
		System.out.print(u.level + " ");
		if (u.bound >= INF) System.out.print("INF");
		else System.out.print(u.bound);

		for (int node : u.path) {
			System.out.print(" " + node);
		}
		System.out.println();
	}

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		if (!sc.hasNextInt()) return;
		N = sc.nextInt();
		int M = sc.nextInt();

		W = new int[N + 1][N + 1];
		for (int i = 1; i <= N; i++) Arrays.fill(W[i], INF);

		for (int i = 0; i < M; i++) {
			int u = sc.nextInt();
			int v = sc.nextInt();
			int w = sc.nextInt();
			W[u][v] = w;
		}

		int nodeIdCounter = 0;
		// Best-First Search를 위한 우선순위 큐 (1순위: Bound 작은 순, 2순위: 먼저 생성된 순)
		PriorityQueue<Node> pq = new PriorityQueue<>((a, b) -> {
			if (a.bound != b.bound) {
				return Integer.compare(a.bound, b.bound);
			}
			return Integer.compare(a.id, b.id);
		});

		Node root = new Node(nodeIdCounter++);
		root.level = 0;
		root.path.add(1);
		root.bound = getBound(root.path);
		printNode(root);
		pq.offer(root);

		int minlength = INF;
		List<Integer> minpath = null;

		while (!pq.isEmpty()) {
			Node u = pq.poll();

			// 현재 노드의 하한값이 지금까지 찾은 최단 투어 길이보다 작을 때만 유망함 (Pruning)
			if (u.bound < minlength) {
				for (int i = 2; i <= N; i++) {
					if (!u.path.contains(i)) {
						Node child = new Node(nodeIdCounter++);
						child.level = u.level + 1;
						child.path.addAll(u.path);
						child.path.add(i);

						// 레벨이 N-2가 되면, 남은 미방문 노드는 단 1개뿐이므로 경로가 자동 완성됨
						if (child.level == N - 2) {
							int remaining = -1;
							for (int r = 2; r <= N; r++) {
								if (!child.path.contains(r)) {
									remaining = r;
									break;
								}
							}
							child.path.add(remaining); // 남은 노드 방문
							child.path.add(1);         // 마지막으로 출발점(1) 귀환

							// 완성된 경로의 실제 투어 길이 계산
							int length = 0;
							boolean isInf = false;
							for (int j = 0; j < child.path.size() - 1; j++) {
								int w = W[child.path.get(j)][child.path.get(j + 1)];
								if (w >= INF) {
									isInf = true;
									break;
								}
								length += w;
							}

							// 경로가 완성되었으므로 Bound는 곧 실제 투어 길이가 됨
							child.bound = isInf ? INF : length;
							printNode(child);

							// 최단 거리 갱신
							if (!isInf && child.bound < minlength) {
								minlength = child.bound;
								minpath = new ArrayList<>(child.path);
							}
						} else {
							// 아직 노드가 더 남았다면 일반적인 Bound 계산 후 큐에 삽입
							child.bound = getBound(child.path);
							printNode(child);

							// 추가 최적화: 유망할 때만 큐에 푸시
							if (child.bound < minlength) {
								pq.offer(child);
							}
						}
					}
				}
			}
		}

		// 최종 결과 출력
		System.out.println(minlength >= INF ? "INF" : minlength);
		if (minpath != null) {
			for (int i = 0; i < minpath.size(); i++) {
				System.out.print(minpath.get(i) + (i == minpath.size() - 1 ? "" : " "));
			}
			System.out.println();
		}
	}

	static class Node {
		int id; // 큐에서 Bound가 같을 때 먼저 생성된 노드가 먼저 나오도록 (FIFO) 유지
		int level;
		int bound;
		List<Integer> path;

		public Node(int id) {
			this.id = id;
			this.path = new ArrayList<>();
		}
	}
}