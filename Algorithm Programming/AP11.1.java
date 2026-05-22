import java.util.*;

public class Main {
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		if (!sc.hasNextInt()) return;

		int n = sc.nextInt();
		int[] w = new int[n];
		for (int i = 0; i < n; i++) w[i] = sc.nextInt();

		int[] p = new int[n];
		for (int i = 0; i < n; i++) p[i] = sc.nextInt();

		Item[] items = new Item[n];
		for (int i = 0; i < n; i++) {
			items[i] = new Item(w[i], p[i]);
		}

		Arrays.sort(items, (a, b) -> Double.compare(b.unit, a.unit));

		int m = sc.nextInt();
		for (int k = 0; k < m; k++) {
			int W = sc.nextInt();
			double maxProfit = 0;
			List<int[]> chosen = new ArrayList<>();
			int currentW = W;

			for (Item item : items) {
				if (currentW >= item.w) {
					maxProfit += item.p;
					currentW -= item.w;
					chosen.add(new int[]{item.w, item.p});
				} else if (currentW > 0) {
					maxProfit += currentW * item.unit;
					chosen.add(new int[]{currentW, (int) (currentW * item.unit)});
					currentW = 0;
					break;
				}
			}

			System.out.println((int) maxProfit);
			for (int[] c : chosen) {
				System.out.println(c[0] + " " + c[1]);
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