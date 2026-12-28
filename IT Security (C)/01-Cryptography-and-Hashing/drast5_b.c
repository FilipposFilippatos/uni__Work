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

//Περίπτωση Β
	BN_hex2bn(&M, "506c65617365207472616e73666572206d652024323030302e416c6963652e");	//Μήνυμα "Please transfer me $2000.Alice."
	BN_hex2bn(&S, "DB3F7CDB93483FC1E70E4EACA650E3C6505A3E5F49EA6EDF3E95E9A7C6C7A320");	//Υπογραφή της Alice.
	BN_hex2bn(&e, "010001");															//Δημόσιο κλειδί (e,n).
	BN_hex2bn(&n, "DCBFFE3E51F62E09CE7032E2677A78946A849DC4CDDE3A4D0CB81629242FB1A5");	//Δημόσιο κλειδί (e,n).

	BN_mod_exp(M1, S, e, n, ctx);														/*Επαλήθευση υπογραφής/αποκρυπτογράφηση με το 
																						δημόσιο κλειδί της Alice.*/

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