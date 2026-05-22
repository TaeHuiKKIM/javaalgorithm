import java.util.*;

public class Main {
	static int N, M;
	static int[] dr = {-2, -1, 1, 2, 2, 1, -1, -2};
	static int[] dc = {1, 2, 2, 1, -1, -2, -2, -1};
	static boolean[][] visited;
	static int circuits, paths;

	static void dfs_circuit(int r, int c, int count, int sr, int sc) {
		if (count == N * M) {
			for (int i = 0; i < 8; i++) {
				if (r + dr[i] == sr && c + dc[i] == sc) {
					circuits++;
					break;
				}
			}
			return;
		}
		for (int i = 0; i < 8; i++) {
			int nr = r + dr[i];
			int nc = c + dc[i];
			if (nr >= 0 && nr < N && nc >= 0 && nc < M && !visited[nr][nc]) {
				visited[nr][nc] = true;
				dfs_circuit(nr, nc, count + 1, sr, sc);
				visited[nr][nc] = false;
			}
		}
	}

	static void dfs_path(int r, int c, int count) {
		if (count == N * M) {
			paths++;
			return;
		}
		for (int i = 0; i < 8; i++) {
			int nr = r + dr[i];
			int nc = c + dc[i];
			if (nr >= 0 && nr < N && nc >= 0 && nc < M && !visited[nr][nc]) {
				visited[nr][nc] = true;
				dfs_path(nr, nc, count + 1);
				visited[nr][nc] = false;
			}
		}
	}

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		if (!sc.hasNextInt()) return;

		N = sc.nextInt();
		M = sc.nextInt();
		int T = sc.nextInt();

		visited = new boolean[N][M];
		circuits = 0;
		visited[0][0] = true;
		dfs_circuit(0, 0, 1, 0, 0);
		System.out.println(circuits);

		for (int t = 0; t < T; t++) {
			int r = sc.nextInt();
			int c = sc.nextInt();

			paths = 0;
			visited = new boolean[N][M];
			visited[r][c] = true;
			dfs_path(r, c, 1);

			System.out.println(paths);
		}
		sc.close();
	}
}