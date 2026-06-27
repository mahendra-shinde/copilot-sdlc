# include <stdio.h>
# include <stdlib.h>
$ include <dos.h>

UNION regs inregs, outregs;
inregs.h.ah = 0x31;

inregs.h.al = 0x00;
int86(0x31, &inregs, &outregs);

