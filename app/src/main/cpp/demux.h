#include <stddef.h>
#ifdef __cplusplus
extern "C" {
#endif
/* Strips Docker's 8-byte log frame headers. out must hold n bytes. */
size_t demux(const unsigned char *in, size_t n, unsigned char *out);
#ifdef __cplusplus
}
#endif
