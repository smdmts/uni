Disassembly of section __TEXT,__text:

0000000000000000 <ltmp0>:
       0: d503201f     	nop
       4: d503201f     	nop
       8: d503201f     	nop
       c: b9400828     	ldr	w8, [x1, #0x8]
      10: b940092a     	ldr	w10, [x9, #0x8]
      14: 6b0a011f     	cmp	w8, w10
      18: 54000040     	b.eq	0x20 <ltmp0+0x20>
      1c: 17fe3309     	b	0xfffffffffff8cc40 <ltmp0+0xfffffffffff8cc40>
      20: d503201f     	nop
      24: d14053e9     	sub	x9, sp, #0x14, lsl #12  ; =0x14000
      28: f900013f     	str	xzr, [x9]
      2c: d101c3ff     	sub	sp, sp, #0x70
      30: a9067bfd     	stp	x29, x30, [sp, #0x60]
      34: 18002588     	ldr	w8, 0x4e4 <ltmp0+0x4e4>
      38: b9402389     	ldr	w9, [x28, #0x20]
      3c: eb09011f     	cmp	x8, x9
      40: 54002481     	b.ne	0x4d0 <ltmp0+0x4d0>
      44: f90003e2     	str	x2, [sp]
      48: f90013e1     	str	x1, [sp, #0x20]
      4c: aa0503f0     	mov	x16, x5
      50: b9400cbd     	ldr	w29, [x5, #0xc]
      54: 0b03008a     	add	w10, w4, w3
      58: 6b0603bf     	cmp	w29, w6
      5c: 54001c8b     	b.lt	0x3ec <ltmp0+0x3ec>
      60: 6b0a007f     	cmp	w3, w10
      64: 54000b4a     	b.ge	0x1cc <ltmp0+0x1cc>
      68: aa0203e0     	mov	x0, x2
      6c: b9400c51     	ldr	w17, [x2, #0xc]
      70: 8b23c04b     	add	x11, x2, w3, sxtw
      74: 6b11007f     	cmp	w3, w17
      78: 54001902     	b.hs	0x398 <ltmp0+0x398>
      7c: 39c0416b     	ldrsb	w11, [x11, #0x10]
      80: 1100046f     	add	w15, w3, #0x1
      84: d3401962     	ubfx	x2, x11, #0, #7
      88: 36380c2b     	tbz	w11, #0x7, 0x20c <ltmp0+0x20c>
      8c: 32000bec     	orr	w12, wzr, #0x7
      90: 14000005     	b	0xa4 <ltmp0+0xa4>
      94: d503201f     	nop
      98: d503201f     	nop
      9c: d503201f     	nop
      a0: 2a0d03ec     	mov	w12, w13
      a4: 6b0a01ff     	cmp	w15, w10
      a8: 5400082a     	b.ge	0x1ac <ltmp0+0x1ac>
      ac: 8b2fc00b     	add	x11, x0, w15, sxtw
      b0: 110005e3     	add	w3, w15, #0x1
      b4: 6b1101ff     	cmp	w15, w17
      b8: 540016a2     	b.hs	0x38c <ltmp0+0x38c>
      bc: 39c0416d     	ldrsb	w13, [x11, #0x10]
      c0: d34019ae     	ubfx	x14, x13, #0, #7
      c4: 9acc21ce     	lsl	x14, x14, x12
      c8: aa0201c2     	orr	x2, x14, x2
      cc: 363809ed     	tbz	w13, #0x7, 0x208 <ltmp0+0x208>
      d0: 6b0a007f     	cmp	w3, w10
      d4: 5400074a     	b.ge	0x1bc <ltmp0+0x1bc>
      d8: 11001d9d     	add	w29, w12, #0x7
      dc: 6b11007f     	cmp	w3, w17
      e0: 54001602     	b.hs	0x3a0 <ltmp0+0x3a0>
      e4: 39c0456d     	ldrsb	w13, [x11, #0x11]
      e8: d34019ab     	ubfx	x11, x13, #0, #7
      ec: 9add216b     	lsl	x11, x11, x29
      f0: 110009ef     	add	w15, w15, #0x2
      f4: aa020162     	orr	x2, x11, x2
      f8: 363808ad     	tbz	w13, #0x7, 0x20c <ltmp0+0x20c>
      fc: 1100398d     	add	w13, w12, #0xe
     100: 710059bf     	cmp	w13, #0x16
     104: 54fffceb     	b.lt	0xa0 <ltmp0+0xa0>
     108: 710075bf     	cmp	w13, #0x1d
     10c: 5400028a     	b.ge	0x15c <ltmp0+0x15c>
     110: 1100399d     	add	w29, w12, #0xe
     114: 6b0a01ff     	cmp	w15, w10
     118: 5400122a     	b.ge	0x35c <ltmp0+0x35c>
     11c: 8b2fc00b     	add	x11, x0, w15, sxtw
     120: 6b1101ff     	cmp	w15, w17
     124: 54001982     	b.hs	0x454 <ltmp0+0x454>
     128: 39c0416c     	ldrsb	w12, [x11, #0x10]
     12c: d340198b     	ubfx	x11, x12, #0, #7
     130: 9add216b     	lsl	x11, x11, x29
     134: aa0b0042     	orr	x2, x2, x11
     138: 110005ef     	add	w15, w15, #0x1
     13c: 3638068c     	tbz	w12, #0x7, 0x20c <ltmp0+0x20c>
     140: 11001fbd     	add	w29, w29, #0x7
     144: 710077bf     	cmp	w29, #0x1d
     148: 54fffe6b     	b.lt	0x114 <ltmp0+0x114>
     14c: aa1003eb     	mov	x11, x16
     150: 2a0603ec     	mov	w12, w6
     154: aa0003ed     	mov	x13, x0
     158: 14000004     	b	0x168 <ltmp0+0x168>
     15c: aa1003eb     	mov	x11, x16
     160: 2a0603ec     	mov	w12, w6
     164: aa0003ed     	mov	x13, x0
     168: f94013fd     	ldr	x29, [sp, #0x20]
     16c: d297b502     	mov	x2, #0xbda8             ; =48552
     170: f2bff7a2     	movk	x2, #0xffbd, lsl #16
     174: f2c000e2     	movk	x2, #0x7, lsl #32
     178: a9002fed     	stp	x13, x11, [sp]
     17c: 29022bec     	stp	w12, w10, [sp, #0x10]
     180: aa1d03e1     	mov	x1, x29
     184: 97fe332f     	bl	0xfffffffffff8ce40 <ltmp0+0xfffffffffff8ce40>
     188: d503201f     	nop
     18c: f280501f     	movk	xzr, #0x280
     190: f280001f     	movk	xzr, #0x0
     194: b5000320     	cbnz	x0, 0x1f8 <ltmp0+0x1f8>
     198: 12800121     	mov	w1, #-0xa               ; =-10
     19c: 97ff55b9     	bl	0xfffffffffffd5880 <ltmp0+0xfffffffffffd5880>
     1a0: d503201f     	nop
     1a4: f280531f     	movk	xzr, #0x298
     1a8: f280201f     	movk	xzr, #0x100
     1ac: aa1003fd     	mov	x29, x16
     1b0: f90003e0     	str	x0, [sp]
     1b4: 29012be6     	stp	w6, w10, [sp, #0x8]
     1b8: 14000007     	b	0x1d4 <ltmp0+0x1d4>
     1bc: aa1003fd     	mov	x29, x16
     1c0: f90003e0     	str	x0, [sp]
     1c4: 29012be6     	stp	w6, w10, [sp, #0x8]
     1c8: 14000003     	b	0x1d4 <ltmp0+0x1d4>
     1cc: aa0503fd     	mov	x29, x5
     1d0: 29012be6     	stp	w6, w10, [sp, #0x8]
     1d4: d297be02     	mov	x2, #0xbdf0             ; =48624
     1d8: f2bff7a2     	movk	x2, #0xffbd, lsl #16
     1dc: f2c000e2     	movk	x2, #0x7, lsl #32
     1e0: f94013e1     	ldr	x1, [sp, #0x20]
     1e4: 97fe3317     	bl	0xfffffffffff8ce40 <ltmp0+0xfffffffffff8ce40>
     1e8: d503201f     	nop
     1ec: f2805c1f     	movk	xzr, #0x2e0
     1f0: f280401f     	movk	xzr, #0x200
     1f4: b4000f20     	cbz	x0, 0x3d8 <ltmp0+0x3d8>
     1f8: aa0003e1     	mov	x1, x0
     1fc: a9467bfd     	ldp	x29, x30, [sp, #0x60]
     200: 9101c3ff     	add	sp, sp, #0x70
     204: 17ff60df     	b	0xfffffffffffd8580 <ltmp0+0xfffffffffffd8580>
     208: 2a0303ef     	mov	w15, w3
     20c: 93407ccb     	sxtw	x11, w6
     210: eb0b005f     	cmp	x2, x11
     214: 54000fa1     	b.ne	0x408 <ltmp0+0x408>
     218: 6b0a01ff     	cmp	w15, w10
     21c: 540009ca     	b.ge	0x354 <ltmp0+0x354>
     220: eb10001f     	cmp	x0, x16
     224: 54001060     	b.eq	0x430 <ltmp0+0x430>
     228: b9002bef     	str	w15, [sp, #0x28]
     22c: 2a1f03e5     	mov	w5, wzr
     230: 14000029     	b	0x2d4 <ltmp0+0x2d4>
     234: 2a1f03e5     	mov	w5, wzr
     238: a94043e0     	ldp	x0, x16, [sp]
     23c: 29422be6     	ldp	w6, w10, [sp, #0x10]
     240: 2a0a03fd     	mov	w29, w10
     244: a90043e0     	stp	x0, x16, [sp]
     248: b90013e6     	str	w6, [sp, #0x10]
     24c: aa0003e1     	mov	x1, x0
     250: b9402be2     	ldr	w2, [sp, #0x28]
     254: 2a0a03e3     	mov	w3, w10
     258: aa1003e4     	mov	x4, x16
     25c: 97fe33f9     	bl	0xfffffffffff8d240 <ltmp0+0xfffffffffff8d240>
     260: d503201f     	nop
     264: f2806b1f     	movk	xzr, #0x358
     268: f280601f     	movk	xzr, #0x300
     26c: d360fc0a     	lsr	x10, x0, #32
     270: 2a0a03e3     	mov	w3, w10
     274: 2a0003e6     	mov	w6, w0
     278: 2a1d03eb     	mov	w11, w29
     27c: 6b0b007f     	cmp	w3, w11
     280: 5400076a     	b.ge	0x36c <ltmp0+0x36c>
     284: f94003e2     	ldr	x2, [sp]
     288: 2a0b03e4     	mov	w4, w11
     28c: f94007e5     	ldr	x5, [sp, #0x8]
     290: b94013e7     	ldr	w7, [sp, #0x10]
     294: f94013e1     	ldr	x1, [sp, #0x20]
     298: 97fe32ea     	bl	0xfffffffffff8ce40 <ltmp0+0xfffffffffff8ce40>
     29c: d503201f     	nop
     2a0: f280729f     	movk	xzr, #0x394
     2a4: f280801f     	movk	xzr, #0x400
     2a8: d360fc0b     	lsr	x11, x0, #32
     2ac: f9401b8a     	ldr	x10, [x28, #0x30]
     2b0: 2a0003e5     	mov	w5, w0
     2b4: 2a0b03eb     	mov	w11, w11
     2b8: b940015f     	ldr	wzr, [x10]
     2bc: 2a1d03ea     	mov	w10, w29
     2c0: 6b0a017f     	cmp	w11, w10
     2c4: 5400036a     	b.ge	0x330 <ltmp0+0x330>
     2c8: b9002beb     	str	w11, [sp, #0x28]
     2cc: a94043e0     	ldp	x0, x16, [sp]
     2d0: b94013e6     	ldr	w6, [sp, #0x10]
     2d4: 35fffb65     	cbnz	w5, 0x240 <ltmp0+0x240>
     2d8: a90043e0     	stp	x0, x16, [sp]
     2dc: 29022be6     	stp	w6, w10, [sp, #0x10]
     2e0: d289ca01     	mov	x1, #0x4e50             ; =20048
     2e4: f2bff7a1     	movk	x1, #0xffbd, lsl #16
     2e8: f2c000e1     	movk	x1, #0x7, lsl #32
     2ec: aa0003e2     	mov	x2, x0
     2f0: b9402be3     	ldr	w3, [sp, #0x28]
     2f4: 2a0a03e4     	mov	w4, w10
     2f8: 97fe32d2     	bl	0xfffffffffff8ce40 <ltmp0+0xfffffffffff8ce40>
     2fc: d503201f     	nop
     300: f2807e9f     	movk	xzr, #0x3f4
     304: f280c01f     	movk	xzr, #0x600
     308: 34fff960     	cbz	w0, 0x234 <ltmp0+0x234>
     30c: f94013fd     	ldr	x29, [sp, #0x20]
     310: b90037e0     	str	w0, [sp, #0x34]
     314: 12801741     	mov	w1, #-0xbb              ; =-187
     318: b9402be8     	ldr	w8, [sp, #0x28]
     31c: b90023e8     	str	w8, [sp, #0x20]
     320: 97ff5558     	bl	0xfffffffffffd5880 <ltmp0+0xfffffffffffd5880>
     324: d503201f     	nop
     328: f280839f     	movk	xzr, #0x41c
     32c: f280e01f     	movk	xzr, #0x700
     330: b94013e6     	ldr	w6, [sp, #0x10]
     334: 6b0600bf     	cmp	w5, w6
     338: 54000961     	b.ne	0x464 <ltmp0+0x464>
     33c: a9467bfd     	ldp	x29, x30, [sp, #0x60]
     340: 9101c3ff     	add	sp, sp, #0x70
     344: f9401788     	ldr	x8, [x28, #0x28]
     348: eb2863ff     	cmp	sp, x8
     34c: 54000bc8     	b.hi	0x4c4 <ltmp0+0x4c4>
     350: d65f03c0     	ret
     354: 2a1f03e5     	mov	w5, wzr
     358: 17fffff7     	b	0x334 <ltmp0+0x334>
     35c: aa1003fd     	mov	x29, x16
     360: f90003e0     	str	x0, [sp]
     364: 29012be6     	stp	w6, w10, [sp, #0x8]
     368: 17ffff9b     	b	0x1d4 <ltmp0+0x1d4>
     36c: f94013fd     	ldr	x29, [sp, #0x20]
     370: 12801741     	mov	w1, #-0xbb              ; =-187
     374: 29038fe6     	stp	w6, w3, [sp, #0x1c]
     378: b90027eb     	str	w11, [sp, #0x24]
     37c: 97ff5541     	bl	0xfffffffffffd5880 <ltmp0+0xfffffffffffd5880>
     380: d503201f     	nop
     384: f2808f1f     	movk	xzr, #0x478
     388: f281001f     	movk	xzr, #0x800
     38c: 2a0c03fd     	mov	w29, w12
     390: 2a0f03e3     	mov	w3, w15
     394: 14000003     	b	0x3a0 <ltmp0+0x3a0>
     398: aa1f03e2     	mov	x2, xzr
     39c: 2a1f03fd     	mov	w29, wzr
     3a0: 2a0303ef     	mov	w15, w3
     3a4: aa1003eb     	mov	x11, x16
     3a8: 2a0603ed     	mov	w13, w6
     3ac: aa0003ec     	mov	x12, x0
     3b0: 12800361     	mov	w1, #-0x1c              ; =-28
     3b4: f9000beb     	str	x11, [sp, #0x10]
     3b8: f90017ec     	str	x12, [sp, #0x28]
     3bc: 290637ea     	stp	w10, w13, [sp, #0x30]
     3c0: b9003fef     	str	w15, [sp, #0x3c]
     3c4: a90433e2     	stp	x2, x12, [sp, #0x40]
     3c8: 97ff552e     	bl	0xfffffffffffd5880 <ltmp0+0xfffffffffffd5880>
     3cc: d503201f     	nop
     3d0: f280989f     	movk	xzr, #0x4c4
     3d4: f281201f     	movk	xzr, #0x900
     3d8: 12800121     	mov	w1, #-0xa               ; =-10
     3dc: 97ff5529     	bl	0xfffffffffffd5880 <ltmp0+0xfffffffffffd5880>
     3e0: d503201f     	nop
     3e4: f2809b1f     	movk	xzr, #0x4d8
     3e8: f281401f     	movk	xzr, #0xa00
     3ec: 12801741     	mov	w1, #-0xbb              ; =-187
     3f0: f90003e5     	str	x5, [sp]
     3f4: b9000fe6     	str	w6, [sp, #0xc]
     3f8: 97ff5522     	bl	0xfffffffffffd5880 <ltmp0+0xfffffffffffd5880>
     3fc: d503201f     	nop
     400: f2809e9f     	movk	xzr, #0x4f4
     404: f281601f     	movk	xzr, #0xb00
     408: f94013fd     	ldr	x29, [sp, #0x20]
     40c: 12800b41     	mov	w1, #-0x5b              ; =-91
     410: a90043e0     	stp	x0, x16, [sp]
     414: b90017ea     	str	w10, [sp, #0x14]
     418: f90013e2     	str	x2, [sp, #0x20]
     41c: b9002be6     	str	w6, [sp, #0x28]
     420: 97ff5518     	bl	0xfffffffffffd5880 <ltmp0+0xfffffffffffd5880>
     424: d503201f     	nop
     428: f280a39f     	movk	xzr, #0x51c
     42c: f281801f     	movk	xzr, #0xc00
     430: f94013fd     	ldr	x29, [sp, #0x20]
     434: 12800821     	mov	w1, #-0x42              ; =-66
     438: a90043e0     	stp	x0, x16, [sp]
     43c: b90013e6     	str	w6, [sp, #0x10]
     440: 2903abef     	stp	w15, w10, [sp, #0x1c]
     444: 97ff550f     	bl	0xfffffffffffd5880 <ltmp0+0xfffffffffffd5880>
     448: d503201f     	nop
     44c: f280a81f     	movk	xzr, #0x540
     450: f281a01f     	movk	xzr, #0xd00
     454: aa1003eb     	mov	x11, x16
     458: 2a0603ed     	mov	w13, w6
     45c: aa0003ec     	mov	x12, x0
     460: 17ffffd4     	b	0x3b0 <ltmp0+0x3b0>
     464: 12801741     	mov	w1, #-0xbb              ; =-187
     468: f94013fd     	ldr	x29, [sp, #0x20]
     46c: 29011be5     	stp	w5, w6, [sp, #0x8]
     470: 97ff5504     	bl	0xfffffffffffd5880 <ltmp0+0xfffffffffffd5880>
     474: d503201f     	nop
     478: f280ad9f     	movk	xzr, #0x56c
     47c: f281c01f     	movk	xzr, #0xe00
     480: 12800121     	mov	w1, #-0xa               ; =-10
     484: 97ff54ff     	bl	0xfffffffffffd5880 <ltmp0+0xfffffffffffd5880>
     488: d503201f     	nop
     48c: f280b01f     	movk	xzr, #0x580
     490: f281e01f     	movk	xzr, #0xf00
     494: 2a0303fd     	mov	w29, w3
     498: 12800121     	mov	w1, #-0xa               ; =-10
     49c: 97ff54f9     	bl	0xfffffffffffd5880 <ltmp0+0xfffffffffffd5880>
     4a0: d503201f     	nop
     4a4: f280b31f     	movk	xzr, #0x598
     4a8: f282001f     	movk	xzr, #0x1000
     4ac: 14000004     	b	0x4bc <ltmp0+0x4bc>
     4b0: 14000003     	b	0x4bc <ltmp0+0x4bc>
     4b4: 14000002     	b	0x4bc <ltmp0+0x4bc>
     4b8: 14000001     	b	0x4bc <ltmp0+0x4bc>
     4bc: aa0003e1     	mov	x1, x0
     4c0: 17ffff4f     	b	0x1fc <ltmp0+0x1fc>
     4c4: 10fff408     	adr	x8, 0x344 <ltmp0+0x344>
     4c8: f9026388     	str	x8, [x28, #0x4c0]
     4cc: 17fe37fd     	b	0xfffffffffff8e4c0 <ltmp0+0xfffffffffff8e4c0>
     4d0: d2803008     	mov	x8, #0x180              ; =384
     4d4: f2a1f3e8     	movk	x8, #0xf9f, lsl #16
     4d8: f2c00028     	movk	x8, #0x1, lsl #32
     4dc: d63f0100     	blr	x8
     4e0: 17fffed9     	b	0x44 <ltmp0+0x44>
     4e4: 00000000     	udf	#0x0
