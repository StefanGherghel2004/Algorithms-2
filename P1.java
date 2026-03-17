import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// clasa folosita in implementarea curenta pentru reprezentarea
// - pereche (nod) - (distanta fata de radacina)
// - pereche (nod1) - (nod2) (muchie)
class Pair implements Comparable<Pair> {
	int nodeOrParent;
	int distanceOrChild;

	public Pair(int node, int distance) {
		this.nodeOrParent = node;
		this.distanceOrChild = distance;
	}

	// necesar pentru sortare
	@Override
	public int compareTo(Pair o) {
		return distanceOrChild - o.distanceOrChild;
	}
}
public class P1 {

	static class Task {
		public static final String INPUT_FILE = "p1.in";
		public static final String OUTPUT_FILE = "p1.out";
		int N;
		int[] dist;

		public void solve() {
			readInput();
			writeOutput(getResult());
		}

		private void readInput() {
			try {
				Scanner sc = new Scanner(new File(INPUT_FILE));
				N = sc.nextInt();
				dist = new int[N + 1];
				for (int i = 1; i <= N; i++) {
					dist[i] = sc.nextInt();
				}

				sc.close();
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}

		private void writeOutput(List<Pair> edges) {
			try {
				PrintWriter pw = new PrintWriter(new File(OUTPUT_FILE));
				if (edges == null) {
					pw.printf("%d\n", -1);
				} else {
					pw.printf("%d\n", edges.size());
					for (Pair edge : edges) {
						pw.printf("%d %d\n", edge.nodeOrParent, edge.distanceOrChild);
					}
				}
				pw.close();
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}

		private List<Pair> getResult() {

			// input invalid (nodul 1 este radacina)
			if (dist[1] != 0) {
				return null;
			}

			List<Pair> nodes = new ArrayList<>();
			for (int i = 1; i <= N; i++) {
				nodes.add(new Pair(i, dist[i]));
			}

			// sortare pentru verificarea invaliditatii grafului de mai jos
			nodes.sort(null);

			// lista fiind sortata putem sa extragem adancimea (distanta unui
			// nod de pe ultimul nivel)
			int maxDepth = nodes.get(nodes.size() - 1).distanceOrChild;

			List<Integer>[] levelNodes = new ArrayList[maxDepth + 1];
			for (int i = 0; i <= maxDepth; i++) {
				levelNodes[i] = new ArrayList<>();
			}

			for (int i = 0; i < N; i++) {
				// extragerea distantei nodului
				int d = nodes.get(i).distanceOrChild;
				// extragerea nodului (numarul)
				int n = nodes.get(i).nodeOrParent;

				// caz de invaliditate al datelor de intrare (nu pot exista
				// mai multe radacini)
				if (n > 1 && d == 0) {
					return null;
				}

				// conditie ce reprezinta lipsa unui nivel din graf 
				if (i < N - 1 && nodes.get(i + 1).distanceOrChild - d > 1) {
					return null;
				}

				// adaugarea nodului la lista de noduri corespunzatoare
				levelNodes[d].add(n);
			}

			List<Pair> edges = new ArrayList<>();
			for (int d = 1; d <= maxDepth; d++) {

				List<Integer> parents = levelNodes[d - 1];
				List<Integer> children = levelNodes[d];
				// index folosit pentru atribuirea unui parinte copiilor
				int index = 0;

				for (int child : children) {
					// cand se ajunge la capatul listei de parinti => de la
					//  inceput
					index = index % parents.size();
					int parent = parents.get(index);
					edges.add(new Pair(parent, child));
					// avansarea in lista de parinti
					index++;
				}

			}

			return edges;
		}

	}

	public static void main(String[] args) {
		new Task().solve();
	}
}
