import java.util.*;

public class Main {
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		if (!sc.hasNextInt()) return;

		int N = sc.nextInt();
		int W = sc.nextInt();

		int[] w = new int[N];
		for (int i = 0; i < N; i++) w[i] = sc.nextInt();

		int[] p = new int[N];
		for (int i = 0; i < N; i++) p[i] = sc.nextInt();

		Item[] items = new Item[N];
		for (int i = 0; i < N; i++) items[i] = new Item(w[i], p[i]);
		Arrays.sort(items); // 내림차순 정렬

		// Bound 기준 최대 힙 (Best-First Search)
		PriorityQueue<Node> pq = new PriorityQueue<>((a, b) -> Integer.compare(b.bound, a.bound));

		Node root = new Node(0, 0, 0);
		root.bound = getBound(root, N, W, items);
		System.out.printf("%d %d %d %d\n", root.level, root.weight, root.profit, root.bound);
		pq.offer(root);

		int maxprofit = 0;

		while (!pq.isEmpty()) {
			Node u = pq.poll();

			// 유망한 노드인 경우에만 자식 노드로 확장
			if (u.bound > maxprofit) {
				// 1. 왼쪽 자식 (아이템 포함)
				Node left = new Node(u.level + 1, u.weight + items[u.level].w, u.profit + items[u.level].p);
				if (left.weight <= W && left.profit > maxprofit) {
					maxprofit = left.profit;
				}
				left.bound = getBound(left, N, W, items);
				System.out.printf("%d %d %d %d\n", left.level, left.weight, left.profit, left.bound);

				if (left.bound > maxprofit) {
					pq.offer(left);
				}

				// 2. 오른쪽 자식 (아이템 미포함)
				Node right = new Node(u.level + 1, u.weight, u.profit);
				right.bound = getBound(right, N, W, items);
				System.out.printf("%d %d %d %d\n", right.level, right.weight, right.profit, right.bound);

				if (right.bound > maxprofit) {
					pq.offer(right);
				}
			}
		}
		System.out.println(maxprofit);
	}

	static int getBound(Node u, int N, int W, Item[] items) {
		// 이미 배낭 용량을 초과했거나 '꽉 찬' 경우 더 이상 넣을 수 없으므로 Bound는 0
		if (u.weight >= W) return 0;

		int profit_bound = u.profit;
		int j = u.level;
		int totweight = u.weight;

		// 넣을 수 있는 만큼 통째로 넣기
		while (j < N && totweight + items[j].w <= W) {
			totweight += items[j].w;
			profit_bound += items[j].p;
			j++;
		}

		// 통째로 넣지 못한 남은 공간은 잘라서(Fractional) 넣었다고 가정하여 바운드 계산
		if (j < N) {
			profit_bound += (int) ((W - totweight) * ((double) items[j].p / items[j].w));
		}
		return profit_bound;
	}

	static class Item implements Comparable<Item> {
		int w, p;

		public Item(int w, int p) {
			this.w = w;
			this.p = p;
		}

		@Override
		public int compareTo(Item o) {
			double r1 = (double) this.p / this.w;
			double r2 = (double) o.p / o.w;
			return Double.compare(r2, r1); // 단위 무게당 이익 내림차순 정렬
		}
	}

	static class Node {
		int level, weight, profit, bound;

		public Node(int level, int weight, int profit) {
			this.level = level;
			this.weight = weight;
			this.profit = profit;
		}
	}
}