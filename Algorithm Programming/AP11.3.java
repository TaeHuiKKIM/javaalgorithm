import java.util.*;

public class Main {
	static int n, W;
	static int[] w, p;
	static int maxprofit;
	static boolean[] best_included;

	static int calculate_bound(int i, int profit, int weight) {
		int totweight = weight;
		int result = profit;
		int j = i;

		while (j < n && totweight + w[j] <= W) {
			totweight += w[j];
			result += p[j];
			j++;
		}

		if (j < n) {
			result += (int) ((W - totweight) * ((double) p[j] / w[j]));
		}

		return result;
	}

	static void knapsack(int i, int profit, int weight, int bound, boolean[] included) {
		if (weight <= W && profit > maxprofit) {
			maxprofit = profit;
			System.arraycopy(included, 0, best_included, 0, n);
		}

		System.out.printf("%d %d %d %d %d\n", i, weight, profit, bound, maxprofit);

		if (bound > maxprofit && weight < W && i < n) {
			included[i] = true;
			knapsack(i + 1, profit + p[i], weight + w[i], bound, included);

			included[i] = false;
			knapsack(i + 1, profit, weight, calculate_bound(i + 1, profit, weight), included);
		}
	}

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		if (!sc.hasNextInt()) return;

		n = sc.nextInt();
		W = sc.nextInt();

		int[] weights = new int[n];
		for (int i = 0; i < n; i++) weights[i] = sc.nextInt();

		int[] profits = new int[n];
		for (int i = 0; i < n; i++) profits[i] = sc.nextInt();

		Item[] items = new Item[n];
		for (int i = 0; i < n; i++) {
			items[i] = new Item(weights[i], profits[i]);
		}

		Arrays.sort(items, (a, b) -> Double.compare(b.unit, a.unit));

		w = new int[n];
		p = new int[n];
		for (int i = 0; i < n; i++) {
			w[i] = items[i].w;
			p[i] = items[i].p;
		}

		maxprofit = 0;
		best_included = new boolean[n];
		boolean[] included = new boolean[n];

		knapsack(0, 0, 0, calculate_bound(0, 0, 0), included);

		System.out.println(maxprofit);
		for (int k = 0; k < n; k++) {
			if (best_included[k]) {
				System.out.println(w[k] + " " + p[k]);
			}
		}
		sc.close();
	}

	static class Item {
		int w, p;
		double unit;

		public Item(int w, int p) {
			this.w = w;
			this.p = p;
			this.unit = (double) p / w;
		}
	}
}