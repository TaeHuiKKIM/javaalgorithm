import java.util.*;

public class Main {
	static final int INF = 999;

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		if (!sc.hasNextInt()) return;

		int N = sc.nextInt();
		int M = sc.nextInt();

		int[][] W = new int[N + 1][N + 1];
		for (int i = 1; i <= N; i++) Arrays.fill(W[i], INF);

		for (int i = 0; i < M; i++) {
			int u = sc.nextInt();
			int v = sc.nextInt();
			int w = sc.nextInt();
			W[u][v] = w;
		}

		int numSubsets = 1 << (N - 1);
		int[][] D = new int[N + 1][numSubsets];
		int[][] P = new int[N + 1][numSubsets];

		// 💡 중요 수정: D 배열의 모든 값을 처음부터 INF로 초기화해야
		// 도달 불가능한 값들이 0으로 출력되는 것을 막을 수 있습니다.
		for (int i = 1; i <= N; i++) {
			Arrays.fill(D[i], INF);
		}

		// 초기화 (크기가 0인 부분집합)
		for (int i = 2; i <= N; i++) {
			D[i][0] = W[i][1];
		}

		// DP 바텀업 채우기
		for (int k = 1; k <= N - 2; k++) {
			for (int A = 1; A < numSubsets; A++) {
				if (Integer.bitCount(A) != k) continue;
				for (int i = 2; i <= N; i++) {
					if ((A & (1 << (i - 2))) != 0) continue; // i가 A에 포함되어 있으면 패스

					for (int j = 2; j <= N; j++) {
						if ((A & (1 << (j - 2))) != 0) {
							int prevA = A & ~(1 << (j - 2));
							int val = W[i][j] + D[j][prevA];

							if (val > INF) val = INF; // INF 초과 방지

							if (val < D[i][A]) {
								D[i][A] = val;
								P[i][A] = j;
							}
						}
					}
				}
			}
		}

		// 출발점 (1번 정점) 처리
		int fullSet = numSubsets - 1;
		for (int j = 2; j <= N; j++) {
			int prevA = fullSet & ~(1 << (j - 2));
			int val = W[1][j] + D[j][prevA];

			if (val > INF) val = INF;

			if (val < D[1][fullSet]) {
				D[1][fullSet] = val;
				P[1][fullSet] = j;
			}
		}

		// 1. 최소 비용 출력
		System.out.println(D[1][fullSet]);

		// 2. 경로 추적 및 출력
		List<Integer> path = new ArrayList<>();
		path.add(1);
		int curr = 1;
		int mask = fullSet;
		for (int k = 0; k < N - 1; k++) {
			int next = P[curr][mask];
			path.add(next);
			mask = mask & ~(1 << (next - 2));
			curr = next;
		}
		path.add(1);

		for (int i = 0; i < path.size(); i++) {
			System.out.print(path.get(i) + (i == path.size() - 1 ? "" : " "));
		}
		System.out.println();

		// 3. D 테이블 출력 (무한이 아닌 값을 i 오름차순, j 오름차순으로)
		for (int i = 1; i <= N; i++) {
			for (int j = 0; j < numSubsets; j++) {
				if (D[i][j] < INF) {
					System.out.println(i + " " + j + " " + D[i][j]);
				}
			}
		}
	}
}