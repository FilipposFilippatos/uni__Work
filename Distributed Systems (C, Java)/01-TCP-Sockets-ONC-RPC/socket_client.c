#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <strings.h>
#include <sys/types.h>
#include <sys/socket.h>
#include <netinet/in.h>
#include <netdb.h>
#include <unistd.h>

#define PORT 9000

// Enum for available choices. Exists to make the code more readable.
enum Choice
{
	CLOSE = 0,
	MEAN_CH = 1,
	MINMAX_CH = 2,
	PRODUCT_CH = 3
};

// Function that requests size and elements of vector Y.
void
vectorInput(int *n, int **Y)
{
	int i;

	printf("==============================\n");
	printf("Give n: ");
	scanf("%d", n);

	if (*n > 0) {
		*Y = (int *) malloc((*n) * sizeof(int));

		printf("Give elements of Y:\n");
		for (i = 0; i < *n; i++) {
			printf("Y[%d] = ", i);
			scanf("%d", &((*Y)[i]));
		}
	}
}

int
main(int argc, char *argv[])
{
	struct sockaddr_in serv_addr;
	struct hostent *server;
	int sock, portno;
	enum Choice ch;
	int tmp;
	int n;
	int *Y;
	int minmax[2];
	float a;
	float mean_result;
	float *product_result;
	int i;

	if (argc < 2) {
		printf("usage: %s socket_server_host\n", argv[0]);
		exit(1);
	}

	// Repeats as long as the user has not chosen CLOSE == 0.
	while (1) {
		printf("0: EXIT\n");
		printf("1: MEAN\n");
		printf("2: MINMAX\n");
		printf("3: PRODUCT\n\n");
		printf("INPUT: ");
		scanf("%d", &tmp);
		ch = tmp;

		if (ch == CLOSE) {
			printf("Closing client...\n");
			break;
		}

		if (ch < MEAN_CH || ch > PRODUCT_CH) {
			printf("Wrong choice\n");
			continue;
		}

		// User gives input data for the calculation.
		n = 0;
		Y = NULL;

		vectorInput(&n, &Y);

		if (n <= 0) {
			printf("Wrong n\n");
			continue;
		}

		if (ch == PRODUCT_CH) {
			printf("Give a: ");
			scanf("%f", &a);
		}

		// Socket client setup
		sock = socket(AF_INET, SOCK_STREAM, 0);
		portno = PORT;
		server = gethostbyname(argv[1]);

		if (server == NULL) {
			printf("No such host\n");
			exit(1);
		}

		serv_addr.sin_family = AF_INET;
		serv_addr.sin_port = htons(portno);

		bcopy((char *) server->h_addr,
		      (char *) &serv_addr.sin_addr.s_addr,
		      server->h_length);

		// Connection with socket server
		if (connect(sock, (struct sockaddr *) &serv_addr, sizeof(serv_addr)) < 0) {
			printf("Failed connection to server\n");
			free(Y);
			continue;
		}

		// Send choice and data to socket server
		send(sock, &ch, sizeof(ch), 0);
		send(sock, &n, sizeof(n), 0);
		send(sock, Y, n * sizeof(int), 0);

		if (ch == PRODUCT_CH)
			send(sock, &a, sizeof(float), 0);

		// Receive and print result from socket server
		if (ch == MEAN_CH) {
			recv(sock, &mean_result, sizeof(float), 0);
			printf("MEAN = %.2f\n", mean_result);
		}
		else if (ch == MINMAX_CH) {
			recv(sock, minmax, 2 * sizeof(int), 0);
			printf("MIN = %d\n", minmax[0]);
			printf("MAX = %d\n", minmax[1]);
		}
		else if (ch == PRODUCT_CH) {
			product_result = (float *) malloc(n * sizeof(float));

			recv(sock, product_result, n * sizeof(float), 0);

			printf("PRODUCT a*Y:\n");
			for (i = 0; i < n; i++)
				printf("result[%d] = %.2f\n", i, product_result[i]);

			free(product_result);
		}

		close(sock);
		free(Y);

		printf("==============================\n");
	}

	exit(0);
}
