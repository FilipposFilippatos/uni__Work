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
	BN_hex2bn(&M, "c2e432ffa4c411f9a14841d241c1b8267f8c828708049a253e5b427bad691555");
	BN_hex2bn(&S, "b413c0b15d0b406a6e8451bbc917e24a30ac54dc0f4335e2cb2525ec35954969e31f628621ddab540b5f3ad8604d9b5a9112c8ff018e2a57ce51709cfe7c1edbe13d32e3659c520010d4a13593bed0e34e5dd64f238186f22ceea81d6e5601488bf31b7558e07b8e758b24accc41d91bec82a10a47627a0ea4355e89de060a9028544500d0e30c69b4d5e92abbf4d5402c7efdc50da2f25d90fe0b76ca503e257f68740e4a1fa4a40cedf3baa6ff30a06a7d84fa12fecb7709d596ebedaecde86f0815bd8e68ef0e56ac8804432593c034be8a41ffa5ec5c3394b24eafac81d693a22359bd8201ba6a86b6815f75bf4cbf3a68cb42558dc7e2d25250c216faa2");	//Υπογραφή της Alice.
	BN_hex2bn(&e, "010001");															//Δημόσιο κλειδί (e,n).
	BN_hex2bn(&n, "D753A40451F899A616484B6727AA9349D039ED0CB0B00087F1672886858C8E63DABCB14038E2D3F5ECA50518B83D3EC5991732EC188CFAF10CA6642185CB071034B052882B1F689BD2B18F12B0B3D2E7881F1FEF387754535F80793F2E1AAAA81E4B2B0DABB763B935B77D14BC594BDF514AD2A1E20CE29082876AAEEAD764D69855E8FDAF1A506C54BC11F2FD4AF29DBB7F0EF4D5BE8E16891255D8C07134EEF6DC2DECC48725868DD821E4B04D0C89DC392617DDF6D79485D80421709D6F6FFF5CBA19E145CB5657287E1C0D4157AAB7B827BBB1E4FA2AEF2123751AAD2D9B86358C9C77B573ADD8942DE4F30C9DEEC14E627E17C0719E2CDEF1F910281933");	//Δημόσιο κλειδί (e,n).

	BN_mod_exp(M1, S, e, n, ctx);														/*Επαλήθευση υπογραφής/αποκρυπτογράφηση με το δημόσιο κλειδί.*/

	if(BN_cmp(M1, M) != 0){
		printf("\n 		***** WARNING: THE SIGNATURES DO NOT MATCH! *****\n");
		printBN("Hash		    : ", M);
		printBN("Decrypted signature : ", M1);
	}
	else{
		printf("\n 		***** Signatures verified! *****\n");
		printBN("Hash		    : ", M);
		printBN("Decrypted signature : ", M1);
	}
	return 0;
}
