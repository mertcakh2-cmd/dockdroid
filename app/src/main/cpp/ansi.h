#include <stddef.h>
#ifdef __cplusplus
extern "C" {
#endif
/* Removes terminal color codes. out must hold n bytes. */
size_t strip_ansi(const unsigned char *in, size_t n, unsigned char *out);
#ifdef __cplusplus
}
#endif
