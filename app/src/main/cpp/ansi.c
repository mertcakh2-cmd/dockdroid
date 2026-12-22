#include "ansi.h"
size_t strip_ansi(const unsigned char *in, size_t n, unsigned char *out) {
    size_t i = 0, o = 0;
    while (i < n) {
        if (in[i] == 27) {
            if (++i < n && in[i++] == '[') {
                while (i < n && (in[i] < 0x40 || in[i] > 0x7E)) i++;
                if (i < n) i++;
            }
        } else if (in[i] == '\r') i++;
        else out[o++] = in[i++];
    }
    return o;
}
