#include <stdio.h>
#include <openssl/bn.h>

#define NBITS 128

void printBN(char *msg, BIGNUM * a){
	
	char * number_str = BN_bn2hex(a);
	printf("%s %s\n", msg, number_str);

	OPENSSL_free(number_str);
}

int main ()
{
	//Δήλσωη μεταβλητών
	BN_CTX *ctx = BN_CTX_new();
	BIGNUM *p  = BN_new();	
	BIGNUM *q  = BN_new();
	BIGNUM *e  = BN_new();
	BIGNUM *d  = BN_new();
	BIGNUM *i  = BN_new();
	BIGNUM *res1  = BN_new();
	BIGNUM *res2  = BN_new();
	BIGNUM *res3  = BN_new();
	BIGNUM *n  = BN_new();
	BIGNUM *M  = BN_new();
	BIGNUM *C  = BN_new();

	//Δήλωση τιμών p,q,e και i=1
	BN_hex2bn(&p, "953AAB9B3F23ED593FBDC690CA10E703");
	BN_hex2bn(&q, "C34EFC7C4C2369164E953553CDF94945");
	BN_hex2bn(&e, "0D88C3");
	BN_dec2bn(&i, "1");

	BN_sub(res1, p, i);					//Υπολογισμόυς του res1=p-1
	BN_sub(res2, q, i);					//Υπολογισμόυς του res2=q-1
	BN_mul(res3, res1, res2, ctx);		//Υπολογισμόυς του (p-1)*(q-1)
	BN_mod_inverse(d, e, res3, ctx);	//Υπολογισμόυς του e*d mod (p-1)*(q-1)=1

	printf("\n********** Task 1 **********");
	printBN("\n\nThe value of d is : ",d);	//Εκτύπωση της τιμής του d

//Δραστηριότητα 2
	printf("\n********** Task 2 **********");
	BN_hex2bn(&M, "46696c6970706f732046696c69707061746f73"); 	//Το όνομα σε δεκαεξαδική μορφή (M)
	printBN("\n\nName 		  :", M);							//Εκτύπωση του M
	BN_mul(n, p, q, ctx);										//Υπολογισμός του n=p*q
	BN_mod_exp(C, M, e, n, ctx);								//Κρυπτογράφηση του ονόματος
	BN_mod_exp(M, C, d, n, ctx);								//Αποκρυπτογράφηση του ονόματος

	printBN("\nEncrypted name    :",C);
	printBN("Decrypted name    :",M);
	
	return 0;
}
