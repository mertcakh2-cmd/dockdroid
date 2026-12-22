#include <string.h>
#include "demux.h"
size_t demux(const unsigned char *in, size_t n, unsigned char *out) {
    size_t i = 0, o = 0;
    while (i + 8 <= n && in[i] <= 2 && !in[i+1] && !in[i+2] && !in[i+3]) {
        size_t len = ((size_t)in[i+4] << 24) | ((size_t)in[i+5] << 16) |
                     ((size_t)in[i+6] << 8) | in[i+7];
        i += 8;
        if (len > n - i) len = n - i;
        memcpy(out + o, in + i, len);
        i += len;
        o += len;
    }
    memcpy(out + o, in + i, n - i); /* TTY logs are raw */
    return o + (n - i);
}
