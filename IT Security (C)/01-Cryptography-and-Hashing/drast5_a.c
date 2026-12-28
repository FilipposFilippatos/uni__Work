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

	BIGNUM *M  = BN_new();
	BIGNUM *M1  = BN_new();
	BIGNUM *S  = BN_new();
	BIGNUM *e  = BN_new();
	BIGNUM *n  = BN_new();

//Περίπτωση Α

	BN_hex2bn(&M, "4c61756e63682061206d697373696c652e");								//Μήνυμα "Launch a missle."
	BN_hex2bn(&S, "643D6F34902D9C7EC90CB0B2BCA36C47FA37165C0005CAB026C0542CBDB6802F");	//Υπογραφή του Bob.
	BN_hex2bn(&e, "010001");															//Δημόσιο κλειδί (e,n).
	BN_hex2bn(&n, "AE1CD4DC432798D933779FBD46C6E1247F0CF1233595113AA51B450F18116115");	//Δημόσιο κλειδί (e,n).

	BN_mod_exp(M1, S, e, n, ctx);														/*Επαλήθευση υπογραφής/αποκρυπτογράφηση με το 
																						δημόσιο κλειδί του Bob.*/
	if(BN_cmp(M1, M) != 0){
		printf("\n 		***** WARNING: THE SIGNATURES DO NOT MATCH! *****\n");
		printBN("Signed message	  : ", M);
		printBN("Decrypted message : ", M1);
	}
	else{
		printf("\n 		***** Signatures verified! *****\n");
		printBN("Signed message	  : ", M);
		printBN("Decrypted message : ", M1);
	}

	BN_hex2bn(&S, "643D6F34902D9C7EC90CB0B2BCA36C47FA37165C0005CAB026C0542CBDB6803F");	//Τροποποίηση της υπογραφής.

	BN_mod_exp(M1, S, e, n, ctx);														/*Επαλήθευση υπογραφής/αποκρυπτογράφηση με το
																						δημόσιο κλειδί του Bob.*/
	

	if(BN_cmp(M1, M) != 0){
		printf("\n 		***** WARNING: THE SIGNATURES DO NOT MATCH! *****\n");
		printBN("Signed message	  : ", M);
		printBN("Decrypted message : ", M1);
	}
	else{
		printf("\n 		***** Signatures verified! *****\n");
		printBN("Signed message	  : ", M);
		printBN("Decrypted message : ", M1);
	}
	return 0;
}










//printBN("\nVerification with modified signature: ", M1);							//Εκτύπωση της επαλήθευσης.