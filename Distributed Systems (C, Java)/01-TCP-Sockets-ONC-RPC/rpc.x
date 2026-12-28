struct vector_input {
    int n;
    int y<>;
};

struct product_input {
    float a;
    int n;
    int y<>;
};

struct minmax_result {
    int minmax[2];
};

struct float_array {
    float arr<>;
};

program CALC_PROG {
    version CALC_VERS {
        float MEAN(vector_input) = 1;
        minmax_result MINMAX(vector_input) = 2;
        float_array PRODUCT(product_input) = 3;
    } = 1;
} = 0x20000000;
