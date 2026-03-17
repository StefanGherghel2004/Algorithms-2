#### STUDENT -  Gherghel Stefan-Ciprian 323CA

## TEMA 2 - Proiectarea Algoritmilor

Pentru implementarea problemelor in **Java** am folosit **scheletul**
problemelor de la **laborator**, modificand minimal gestionarea input-ului
diferit al fiecarei probleme in parte.

#### PROBLEMA 1
Prima lectura a enuntului m-a dus initial cu gandul la **rezolvarea cazurilor de
imposibilitate a construirii grafului** cerut, respectiv cazul in care **"se
sare peste o distanta"**.

M-am gandit sa realizez **aceasta verificare inainte de construirea efectiva**
a grafului care va avea eventuale nivele lipsa. Am folosit o **clasa ce
reprezinta o pereche de numere** pentru a stoca **nodul si distanta fata de
radacina** a acestuia pentru a putea **realiza sortarea** ce faciliteaza
**verificarea distantelor lipsa** (daca in lista rezultata doua **elemente
vecine** au **distanta** dintre ele **mai mare decat 1**).
Am adaugat si **verificarea ca datele de intrare sa fie conforme** cu enuntul
(0 sa apara doar pe prima pozitie).

Pentru a construi graful corespunzator am utilizat urmatoarele:

**Vectorul listelor de noduri aflate la acelasi nivel**
````Java
List<Integer>[] levelNodes = new ArrayList[maxDepth + 1];
	for (int i = 0; i <= maxDepth; i++) {
		levelNodes[i] = new ArrayList<>();
	}

	for (int i = 0; i < N; i++) {
		int d = nodes.get(i).distanceOrChild;
		int n = nodes.get(i).nodeOrParent;

        // verificarile mentionate mai sus
		if (n > 1 && d == 0) {
			return null;
		}
		if (i < N - 1 && nodes.get(i + 1).distanceOrChild - d > 1) {
			return null;
		}
        //

		levelNodes[d].add(n);
	}
````
Am utilizat vectorul de mai sus pentru a stoca nodurile aflat la acelasi nivel:
**levelNodes[d]** contine nodurile aflate la **distanta d fata de radacina**.

**Atribuirea copiilor parintilor aflati in nivelul superior**
````Java
List<Pair> edges = new ArrayList<>();
	for (int d = 1; d <= maxDepth; d++) {

		List<Integer> parents = levelNodes[d - 1];
		List<Integer> children = levelNodes[d];
		int index = 0;

		for (int child : children) {
			index = index % parents.size();
			int parent = parents.get(index);
			edges.add(new Pair(parent, child));
			index++;
		}

	}

return edges;
````
Rezultatul dorit **(graful) este construit in modul de mai sus** - fiecarui
**parinte** de la un nivel **ii este atribuit un copil de la nivelul inferior**
pana **acestia se epuizeaza** (alta varianta putea sa fie calcularea unui
numar mediu de **copii per parinte** dar aceasta nu aducea niciun avantaj si
reprezenta o implementare mai neclara).

Implementarea de mai sus produce un **graf destul de echilibrat** (pentru
verificarea solutiei este totusi irelevant deoarece orice atribuire de acest
fel ar avea **acelasi numar de muchii construite**).

Am **reutilizat clasa Pair** mentionata mai sus pentru reprezentarea
unei muchii.

###### **Complexitate spatiala**

Din punct de vedere al complexitatii spatiale mentionam urmatoarele:

- vector distante              - **O(N)**
- lista noduri                 - **O(N)**
- vector distante              - **O(N)** (in total toate nivelele contin toate
nodurile)
- lista muchii                 - **O(N)** (fiecare nod cu exceptia radacinii o
sa fie conectat cu parintele sau)

**Complexitate spatiala finala** => **S(n) = O(N)**
###### **Complexitate temporala**

Din punct de vedere al complexitatii temporale mentionam urmatoarele:

- construirea listei de noduri  - **O(N)**
- sortarea listei de noduri     - **O(N * logN)**
- initializare vector nivele    - **O(MaxDepth), MaxDepth < N**
- atribuire pe nivele           - **O(N)**
- construire graf               - **O(N)**

**Complexitate temporala finala** => **T(n) = O(N * logN)** (daca nu foloseam
sortarea pentru eliminarea incipienta a cazurilor de eroare aveam **complexitate
mai buna**)

#### PROBLEMA 2

Ca intuitie initiala problema a doua consta evident **dintr-o parcurgere a
unui graf** (avand in vedere si **bucata de materie** pe care o acopera 
**:))))** ). Am ales sa fac o **parcurgere DFS** dupa implementarea pe care am
facut-o la laborator (aceea reprezentand la randul sau **o "traducere" din
pseudocod** a algoritmului). 
In cazul acestei probleme **implementarea DFS se caracterizeaza prin:**

**Caracterizarea vecinilor unui patratel** - Un patratel are **vecini sus, jos,
la dreapta si respectiv la stanga.** Am folosit **enum-ul**, respectiv
**functia** definita mai jos pentru a gestiona **calcularea noilor coordonate**
pentru vecini:

````Java
enum Direction {
	UP, DOWN, LEFT, RIGHT
}

public Cell handle5Direction(Direction dir) {
		switch (dir) {
			case UP:
				return new Cell(x - 1, y);
			case DOWN:
				return new Cell(x + 1, y);
			case LEFT:
				return new Cell(x, y - 1);
			case RIGHT:
				return new Cell(x, y + 1);
			default:
				return null;
		}
}
````
**Decizia privind introducerea unui vecin in aria conectata** - Initial am
incercat o implementare care decidea adaugarea unui vecin in aria conectata
daca acesta, fiind adaugat, facea ca **diferenta dintre minimul si maximul**
ariei construite in parcurgerea curenta sa **nu fie mai mare decat K**.
Aceasta facea 16.5/30p deoarece probabil aveam o problema cu **notificarea
globala a celuleLor ce nu pot fi adaugate** intr-o anume componenta si
**acestea nu mai erau incluse in alte parcurgeri**.

In a doua implementare am schimbat oleaca abordarea la modul in care **adaug
in componenta conectata doar **elemente ce au valorea in intervalul
[val_elem_start, val_elem_start + K]** (elementul de start fiind **folosit drept
un pivot pe care se construieste componenta**), astfel asigurand proprietatea
pentru orice componenta calculata. 
Algoritmul folosit **face aceasta parcurgere pentru fiecare celula din matrice**
si **actualizeaza valoarea ariei maxime** (care consta in numarul de celule din
care e alcatuita o componenta).

De asemenea pentru fiecare explorare **resetez** matricea booleana ce
gestioneaza celulele deja vizitate pentru determinarea corecta a
fiecarei componente individuale:

````Java
private int componentExploration(Cell cell) {
			// dam "clean" la matricea booleana de vizite pentru o noua
			// parcurgere
			visited = new boolean[N][M];
            // ...
}
````
Merita mentionat faptul ca implementarea putea foarte bine sa **fie facuta cu
o parcurgere BFS** (folosind o **coada in loc de o stiva**), rezultatul final
fiind acelasi (**nu** e o problema ce **depinde de ordinea de parcurgere a
celuleor**, in final fiind obtinuta componenta maximala dpdv al proprietatilor
de minim si maxim).
Putem spune ca am ales DFS pentru ca nu imi place sa stau la coada **:)))**.

###### **Complexitate spatiala**

Din punct de vedere al spatiului folosit de implementarea aleasa de mine
avem urmatoarele:

- matricea ce stocheaza valorile celulelor - **O(N * M)**
- matricea booleana de vizitari            - **O(N * M)**
(banuiesc ca e eliberata de fiecare data cand dau "clean")
- stiva DFS-ului (cel mai rau caz)         - **O(N * M)**

**Complexitatea spatiala finala** => **S(n) = O(N * M)**

###### **Complexitate temporala**

Din punct de vedere temporal notam urmatoarele:

- functia DFS                - **O (N * M)** (poate sa exploreze toate celulele
in cel mai rau caz)
- numarul de apeluri ale DFS - **O (N * M)** (pentru fiecare celula)

**Complexitatea temporala finala** => **T(n) = O(N ^ 2 * M * 2)**