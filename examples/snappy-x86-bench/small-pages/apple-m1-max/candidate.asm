Disassembly of section __TEXT,__text:

0000000000000000 <ltmp0>:
       0: d503201f     	nop
       4: d503201f     	nop
       8: d503201f     	nop
       c: b9400828     	ldr	w8, [x1, #0x8]
      10: b940092a     	ldr	w10, [x9, #0x8]
      14: 6b0a011f     	cmp	w8, w10
      18: 54000040     	b.eq	0x20 <ltmp0+0x20>
      1c: 17fe30e9     	b	0xfffffffffff8c3c0 <ltmp0+0xfffffffffff8c3c0>
      20: d503201f     	nop
      24: d14053e9     	sub	x9, sp, #0x14, lsl #12  ; =0x14000
      28: f900013f     	str	xzr, [x9]
      2c: d10203ff     	sub	sp, sp, #0x80
      30: a9077bfd     	stp	x29, x30, [sp, #0x70]
      34: 18006028     	ldr	w8, 0xc38 <ltmp0+0xc38>
      38: b9402389     	ldr	w9, [x28, #0x20]
      3c: eb09011f     	cmp	x8, x9
      40: 54005f21     	b.ne	0xc24 <ltmp0+0xc24>
      44: f90003e1     	str	x1, [sp]
      48: b90017e4     	str	w4, [sp, #0x14]
      4c: 37f84e23     	tbnz	w3, #0x1f, 0xa10 <ltmp0+0xa10>
      50: 37f84e04     	tbnz	w4, #0x1f, 0xa10 <ltmp0+0xa10>
      54: aa0203ea     	mov	x10, x2
      58: b9400c5a     	ldr	w26, [x2, #0xc]
      5c: 4b03034b     	sub	w11, w26, w3
      60: 6b0b009f     	cmp	w4, w11
      64: 54004d6c     	b.gt	0xa10 <ltmp0+0xa10>
      68: 2a0603eb     	mov	w11, w6
      6c: 37f84e66     	tbnz	w6, #0x1f, 0xa38 <ltmp0+0xa38>
      70: aa0503ed     	mov	x13, x5
      74: b9400cbb     	ldr	w27, [x5, #0xc]
      78: 0b04006e     	add	w14, w3, w4
      7c: 6b06037f     	cmp	w27, w6
      80: 54004eeb     	b.lt	0xa5c <ltmp0+0xa5c>
      84: 6b0e007f     	cmp	w3, w14
      88: 5400066a     	b.ge	0x154 <ltmp0+0x154>
      8c: 8b23c04c     	add	x12, x2, w3, sxtw
      90: 6b1a007f     	cmp	w3, w26
      94: 540050e2     	b.hs	0xab0 <ltmp0+0xab0>
      98: 39c04190     	ldrsb	w16, [x12, #0x10]
      9c: 11000460     	add	w0, w3, #0x1
      a0: d3401a02     	ubfx	x2, x16, #0, #7
      a4: 363808b0     	tbz	w16, #0x7, 0x1b8 <ltmp0+0x1b8>
      a8: 6b0e001f     	cmp	w0, w14
      ac: 5400054a     	b.ge	0x154 <ltmp0+0x154>
      b0: 11001061     	add	w1, w3, #0x4
      b4: 11000870     	add	w16, w3, #0x2
      b8: 6b1a003f     	cmp	w1, w26
      bc: 54005062     	b.hs	0xac8 <ltmp0+0xac8>
      c0: 39c04591     	ldrsb	w17, [x12, #0x11]
      c4: d3791a2f     	ubfiz	x15, x17, #7, #7
      c8: aa0201e2     	orr	x2, x15, x2
      cc: 36380671     	tbz	w17, #0x7, 0x198 <ltmp0+0x198>
      d0: 6b0e021f     	cmp	w16, w14
      d4: 5400040a     	b.ge	0x154 <ltmp0+0x154>
      d8: 39c04991     	ldrsb	w17, [x12, #0x12]
      dc: d3721a2f     	ubfiz	x15, x17, #14, #7
      e0: 11000c60     	add	w0, w3, #0x3
      e4: aa0201e2     	orr	x2, x15, x2
      e8: 36380631     	tbz	w17, #0x7, 0x1ac <ltmp0+0x1ac>
      ec: 6b0e001f     	cmp	w0, w14
      f0: 5400032a     	b.ge	0x154 <ltmp0+0x154>
      f4: 39c04d90     	ldrsb	w16, [x12, #0x13]
      f8: d36b1a0f     	ubfiz	x15, x16, #21, #7
      fc: aa0201e2     	orr	x2, x15, x2
     100: 363804f0     	tbz	w16, #0x7, 0x19c <ltmp0+0x19c>
     104: 6b0e003f     	cmp	w1, w14
     108: 5400026a     	b.ge	0x154 <ltmp0+0x154>
     10c: 39c0518f     	ldrsb	w15, [x12, #0x14]
     110: 3638290f     	tbz	w15, #0x7, 0x630 <ltmp0+0x630>
     114: d29fdd02     	mov	x2, #0xfee8             ; =65256
     118: f2bff7a2     	movk	x2, #0xffbd, lsl #16
     11c: f2c000e2     	movk	x2, #0x7, lsl #32
     120: aa0a03fd     	mov	x29, x10
     124: f90007e5     	str	x5, [sp, #0x8]
     128: 29023be6     	stp	w6, w14, [sp, #0x10]
     12c: f94003e1     	ldr	x1, [sp]
     130: 97fe3124     	bl	0xfffffffffff8c5c0 <ltmp0+0xfffffffffff8c5c0>
     134: d503201f     	nop
     138: f280459f     	movk	xzr, #0x22c
     13c: f280001f     	movk	xzr, #0x0
     140: b4004e00     	cbz	x0, 0xb00 <ltmp0+0xb00>
     144: aa0003e1     	mov	x1, x0
     148: a9477bfd     	ldp	x29, x30, [sp, #0x70]
     14c: 910203ff     	add	sp, sp, #0x80
     150: 17ff60dc     	b	0xfffffffffffd84c0 <ltmp0+0xfffffffffffd84c0>
     154: d29fe602     	mov	x2, #0xff30             ; =65328
     158: f2bff7a2     	movk	x2, #0xffbd, lsl #16
     15c: f2c000e2     	movk	x2, #0x7, lsl #32
     160: aa0a03fd     	mov	x29, x10
     164: f90007e5     	str	x5, [sp, #0x8]
     168: 29023be6     	stp	w6, w14, [sp, #0x10]
     16c: f94003e1     	ldr	x1, [sp]
     170: 97fe3114     	bl	0xfffffffffff8c5c0 <ltmp0+0xfffffffffff8c5c0>
     174: d503201f     	nop
     178: f2804d9f     	movk	xzr, #0x26c
     17c: f280201f     	movk	xzr, #0x100
     180: b5fffe20     	cbnz	x0, 0x144 <ltmp0+0x144>
     184: 12800121     	mov	w1, #-0xa               ; =-10
     188: 97ff51ee     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     18c: d503201f     	nop
     190: f280509f     	movk	xzr, #0x284
     194: f280401f     	movk	xzr, #0x200
     198: 2a1003e1     	mov	w1, w16
     19c: 2a0103ec     	mov	w12, w1
     1a0: 2a0003e1     	mov	w1, w0
     1a4: 2a0c03e0     	mov	w0, w12
     1a8: 14000002     	b	0x1b0 <ltmp0+0x1b0>
     1ac: 2a1003e1     	mov	w1, w16
     1b0: b90023e0     	str	w0, [sp, #0x20]
     1b4: 14000003     	b	0x1c0 <ltmp0+0x1c0>
     1b8: b90023e0     	str	w0, [sp, #0x20]
     1bc: 2a0303e1     	mov	w1, w3
     1c0: 93407ccc     	sxtw	x12, w6
     1c4: eb0c005f     	cmp	x2, x12
     1c8: 54004a61     	b.ne	0xb14 <ltmp0+0xb14>
     1cc: 714004df     	cmp	w6, #0x1, lsl #12       ; =0x1000
     1d0: 540005cc     	b.gt	0x288 <ltmp0+0x288>
     1d4: 4b0101cf     	sub	w15, w14, w1
     1d8: 510005ec     	sub	w12, w15, #0x1
     1dc: 7103019f     	cmp	w12, #0xc0
     1e0: 540003ab     	b.lt	0x254 <ltmp0+0x254>
     1e4: 6b06019f     	cmp	w12, w6
     1e8: 5400036a     	b.ge	0x254 <ltmp0+0x254>
     1ec: eb05015f     	cmp	x10, x5
     1f0: 54000320     	b.eq	0x254 <ltmp0+0x254>
     1f4: 29016be6     	stp	w6, w26, [sp, #0x8]
     1f8: f9000be5     	str	x5, [sp, #0x10]
     1fc: 29033bfb     	stp	w27, w14, [sp, #0x18]
     200: aa0a03fd     	mov	x29, x10
     204: aa0a03e1     	mov	x1, x10
     208: b94023e2     	ldr	w2, [sp, #0x20]
     20c: 2a0e03e3     	mov	w3, w14
     210: 97fe31ec     	bl	0xfffffffffff8c9c0 <ltmp0+0xfffffffffff8c9c0>
     214: d503201f     	nop
     218: f280619f     	movk	xzr, #0x30c
     21c: f280601f     	movk	xzr, #0x300
     220: 34002240     	cbz	w0, 0x668 <ltmp0+0x668>
     224: aa1d03e1     	mov	x1, x29
     228: 29438be3     	ldp	w3, w2, [sp, #0x1c]
     22c: 97fe31e5     	bl	0xfffffffffff8c9c0 <ltmp0+0xfffffffffff8c9c0>
     230: d503201f     	nop
     234: f280651f     	movk	xzr, #0x328
     238: f280801f     	movk	xzr, #0x400
     23c: 34002200     	cbz	w0, 0x67c <ltmp0+0x67c>
     240: aa1d03ea     	mov	x10, x29
     244: b9400beb     	ldr	w11, [sp, #0x8]
     248: f9400bed     	ldr	x13, [sp, #0x10]
     24c: b9401fee     	ldr	w14, [sp, #0x1c]
     250: 1400000e     	b	0x288 <ltmp0+0x288>
     254: 510015d5     	sub	w21, w14, #0x5
     258: b94023ef     	ldr	w15, [sp, #0x20]
     25c: 6b1501ff     	cmp	w15, w21
     260: 5400218c     	b.gt	0x690 <ltmp0+0x690>
     264: 51001f76     	sub	w22, w27, #0x7
     268: 37f848d6     	tbnz	w22, #0x1f, 0xb80 <ltmp0+0xb80>
     26c: 51001f44     	sub	w4, w26, #0x7
     270: 37f84884     	tbnz	w4, #0x1f, 0xb80 <ltmp0+0xb80>
     274: 51004178     	sub	w24, w11, #0x10
     278: 51004357     	sub	w23, w26, #0x10
     27c: b24003f9     	orr	x25, xzr, #0x1
     280: 2a1f03ec     	mov	w12, wzr
     284: 140000a3     	b	0x510 <ltmp0+0x510>
     288: b94023f0     	ldr	w16, [sp, #0x20]
     28c: 6b0e021f     	cmp	w16, w14
     290: 54001d8a     	b.ge	0x640 <ltmp0+0x640>
     294: 2a1f03e5     	mov	w5, wzr
     298: 14000028     	b	0x338 <ltmp0+0x338>
     29c: 2a1f03e5     	mov	w5, wzr
     2a0: 2a0e03fd     	mov	w29, w14
     2a4: f90007ea     	str	x10, [sp, #0x8]
     2a8: b90013eb     	str	w11, [sp, #0x10]
     2ac: f9000fed     	str	x13, [sp, #0x18]
     2b0: aa0a03e1     	mov	x1, x10
     2b4: 2a1003e2     	mov	w2, w16
     2b8: 2a0e03e3     	mov	w3, w14
     2bc: aa0d03e4     	mov	x4, x13
     2c0: 2a0b03e6     	mov	w6, w11
     2c4: 97fe31bf     	bl	0xfffffffffff8c9c0 <ltmp0+0xfffffffffff8c9c0>
     2c8: d503201f     	nop
     2cc: f280781f     	movk	xzr, #0x3c0
     2d0: f280a01f     	movk	xzr, #0x500
     2d4: d360fc0a     	lsr	x10, x0, #32
     2d8: 2a0a03e3     	mov	w3, w10
     2dc: 2a0003e6     	mov	w6, w0
     2e0: 2a1d03ea     	mov	w10, w29
     2e4: 6b1d007f     	cmp	w3, w29
     2e8: 54003cea     	b.ge	0xa84 <ltmp0+0xa84>
     2ec: a9400be1     	ldp	x1, x2, [sp]
     2f0: 2a1d03e4     	mov	w4, w29
     2f4: b94013e7     	ldr	w7, [sp, #0x10]
     2f8: f9400fe5     	ldr	x5, [sp, #0x18]
     2fc: 97fe30b1     	bl	0xfffffffffff8c5c0 <ltmp0+0xfffffffffff8c5c0>
     300: d503201f     	nop
     304: f2807f1f     	movk	xzr, #0x3f8
     308: f280c01f     	movk	xzr, #0x600
     30c: d360fc0b     	lsr	x11, x0, #32
     310: f9401b8a     	ldr	x10, [x28, #0x30]
     314: 2a0003e5     	mov	w5, w0
     318: 2a0b03f0     	mov	w16, w11
     31c: b940015f     	ldr	wzr, [x10]
     320: 2a1d03ee     	mov	w14, w29
     324: 6b1d021f     	cmp	w16, w29
     328: 5400054a     	b.ge	0x3d0 <ltmp0+0x3d0>
     32c: f94007ea     	ldr	x10, [sp, #0x8]
     330: b94013eb     	ldr	w11, [sp, #0x10]
     334: f9400fed     	ldr	x13, [sp, #0x18]
     338: 35fffb45     	cbnz	w5, 0x2a0 <ltmp0+0x2a0>
     33c: 4b1001cf     	sub	w15, w14, w16
     340: 6b0b01ff     	cmp	w15, w11
     344: 54fffaca     	b.ge	0x29c <ltmp0+0x29c>
     348: eb0d015f     	cmp	x10, x13
     34c: 540017e0     	b.eq	0x648 <ltmp0+0x648>
     350: 7140057f     	cmp	w11, #0x1, lsl #12      ; =0x1000
     354: 5400022d     	b.le	0x398 <ltmp0+0x398>
     358: 29013beb     	stp	w11, w14, [sp, #0x8]
     35c: f9000bed     	str	x13, [sp, #0x10]
     360: b9001bf0     	str	w16, [sp, #0x18]
     364: aa0a03fd     	mov	x29, x10
     368: aa0a03e1     	mov	x1, x10
     36c: 2a1003e2     	mov	w2, w16
     370: 2a0e03e3     	mov	w3, w14
     374: 97fe3193     	bl	0xfffffffffff8c9c0 <ltmp0+0xfffffffffff8c9c0>
     378: d503201f     	nop
     37c: f2808e1f     	movk	xzr, #0x470
     380: f281001f     	movk	xzr, #0x800
     384: 34001660     	cbz	w0, 0x650 <ltmp0+0x650>
     388: aa1d03ea     	mov	x10, x29
     38c: 29413beb     	ldp	w11, w14, [sp, #0x8]
     390: f9400bed     	ldr	x13, [sp, #0x10]
     394: b9401bf0     	ldr	w16, [sp, #0x18]
     398: 2a0e03fd     	mov	w29, w14
     39c: f90007ea     	str	x10, [sp, #0x8]
     3a0: b90013eb     	str	w11, [sp, #0x10]
     3a4: f9000fed     	str	x13, [sp, #0x18]
     3a8: aa0a03e1     	mov	x1, x10
     3ac: 2a1003e2     	mov	w2, w16
     3b0: 2a0e03e3     	mov	w3, w14
     3b4: aa0d03e4     	mov	x4, x13
     3b8: 2a0b03e5     	mov	w5, w11
     3bc: 97fe3181     	bl	0xfffffffffff8c9c0 <ltmp0+0xfffffffffff8c9c0>
     3c0: d503201f     	nop
     3c4: f280971f     	movk	xzr, #0x4b8
     3c8: f281201f     	movk	xzr, #0x900
     3cc: 17ffffc2     	b	0x2d4 <ltmp0+0x2d4>
     3d0: b94013eb     	ldr	w11, [sp, #0x10]
     3d4: 2a0503ec     	mov	w12, w5
     3d8: 6b0b019f     	cmp	w12, w11
     3dc: 54003c41     	b.ne	0xb64 <ltmp0+0xb64>
     3e0: a9477bfd     	ldp	x29, x30, [sp, #0x70]
     3e4: 910203ff     	add	sp, sp, #0x80
     3e8: f9401788     	ldr	x8, [x28, #0x28]
     3ec: eb2863ff     	cmp	sp, x8
     3f0: 54004148     	b.hi	0xc18 <ltmp0+0xc18>
     3f4: d65f03c0     	ret
     3f8: 8b2cc1af     	add	x15, x13, w12, sxtw
     3fc: 37f839f1     	tbnz	w17, #0x1f, 0xb38 <ltmp0+0xb38>
     400: 37f839cc     	tbnz	w12, #0x1f, 0xb38 <ltmp0+0xb38>
     404: 6b14035f     	cmp	w26, w20
     408: 54003983     	b.lo	0xb38 <ltmp0+0xb38>
     40c: 6b13037f     	cmp	w27, w19
     410: 54003943     	b.lo	0xb38 <ltmp0+0xb38>
     414: 290213ee     	stp	w14, w4, [sp, #0x10]
     418: 910041e1     	add	x1, x15, #0x10
     41c: aa0d03fd     	mov	x29, x13
     420: b9000ffb     	str	w27, [sp, #0xc]
     424: 2a0b03fb     	mov	w27, w11
     428: b9000bfa     	str	w26, [sp, #0x8]
     42c: aa0a03fa     	mov	x26, x10
     430: 8b30c322     	add	x2, x25, w16, sxtw
     434: 97fe4aa1     	bl	0xfffffffffff92eb8 <ltmp0+0xfffffffffff92eb8>
     438: d503201f     	nop
     43c: f280001f     	movk	xzr, #0x0
     440: f280001f     	movk	xzr, #0x0
     444: aa1a03ea     	mov	x10, x26
     448: 2a1b03eb     	mov	w11, w27
     44c: aa1d03ed     	mov	x13, x29
     450: 29416ffa     	ldp	w26, w27, [sp, #0x8]
     454: 294213ee     	ldp	w14, w4, [sp, #0x10]
     458: 14000025     	b	0x4ec <ltmp0+0x4ec>
     45c: 12001610     	and	w16, w16, #0x3f
     460: 0b100185     	add	w5, w12, w16
     464: 4b0f01c6     	sub	w6, w14, w15
     468: 0b1001e1     	add	w1, w15, w16
     46c: 11000602     	add	w2, w16, #0x1
     470: 110004b3     	add	w19, w5, #0x1
     474: 510004dd     	sub	w29, w6, #0x1
     478: 11000834     	add	w20, w1, #0x2
     47c: 7100f05f     	cmp	w2, #0x3c
     480: 540027ac     	b.gt	0x974 <ltmp0+0x974>
     484: 6b1d005f     	cmp	w2, w29
     488: 540028ac     	b.gt	0x99c <ltmp0+0x99c>
     48c: 6b03005f     	cmp	w2, w3
     490: 5400298c     	b.gt	0x9c0 <ltmp0+0x9c0>
     494: 7100405f     	cmp	w2, #0x10
     498: 54fffb0c     	b.gt	0x3f8 <ltmp0+0x3f8>
     49c: 6b17023f     	cmp	w17, w23
     4a0: 54fffacc     	b.gt	0x3f8 <ltmp0+0x3f8>
     4a4: 6b18019f     	cmp	w12, w24
     4a8: 540029cc     	b.gt	0x9e0 <ltmp0+0x9e0>
     4ac: 6b04023f     	cmp	w17, w4
     4b0: 540018e2     	b.hs	0x7cc <ltmp0+0x7cc>
     4b4: f940001d     	ldr	x29, [x0]
     4b8: 6b16019f     	cmp	w12, w22
     4bc: 54001a22     	b.hs	0x800 <ltmp0+0x800>
     4c0: 2a0c03f0     	mov	w16, w12
     4c4: 8b30c1a1     	add	x1, x13, w16, sxtw
     4c8: 110025e0     	add	w0, w15, #0x9
     4cc: f900083d     	str	x29, [x1, #0x10]
     4d0: 11002210     	add	w16, w16, #0x8
     4d4: 6b04001f     	cmp	w0, w4
     4d8: 54001aa2     	b.hs	0x82c <ltmp0+0x82c>
     4dc: f84190fd     	ldur	x29, [x7, #0x19]
     4e0: 6b16021f     	cmp	w16, w22
     4e4: 54001ba2     	b.hs	0x858 <ltmp0+0x858>
     4e8: f9000c3d     	str	x29, [x1, #0x18]
     4ec: f9401b8c     	ldr	x12, [x28, #0x30]
     4f0: b940019f     	ldr	wzr, [x12]
     4f4: 6b15029f     	cmp	w20, w21
     4f8: 540007ec     	b.gt	0x5f4 <ltmp0+0x5f4>
     4fc: 2a1403ef     	mov	w15, w20
     500: 2a1303ec     	mov	w12, w19
     504: d503201f     	nop
     508: d503201f     	nop
     50c: d503201f     	nop
     510: 8b2fc147     	add	x7, x10, w15, sxtw
     514: 6b1a01ff     	cmp	w15, w26
     518: 54000c42     	b.hs	0x6a0 <ltmp0+0x6a0>
     51c: 39c040e6     	ldrsb	w6, [x7, #0x10]
     520: 120004c2     	and	w2, w6, #0x3
     524: 53027cd0     	lsr	w16, w6, #2
     528: 4b0c0163     	sub	w3, w11, w12
     52c: 910044e0     	add	x0, x7, #0x11
     530: 110005f1     	add	w17, w15, #0x1
     534: 34fff942     	cbz	w2, 0x45c <ltmp0+0x45c>
     538: 12000a01     	and	w1, w16, #0x7
     53c: 531d70d0     	lsl	w16, w6, #3
     540: 7100045f     	cmp	w2, #0x1
     544: 54001a01     	b.ne	0x884 <ltmp0+0x884>
     548: 11001033     	add	w19, w1, #0x4
     54c: 12180a02     	and	w2, w16, #0x700
     550: 6b1a023f     	cmp	w17, w26
     554: 54000bc2     	b.hs	0x6cc <ltmp0+0x6cc>
     558: 39400011     	ldrb	w17, [x0]
     55c: 2a020220     	orr	w0, w17, w2
     560: 4b000190     	sub	w16, w12, w0
     564: 110009ef     	add	w15, w15, #0x2
     568: 7100001f     	cmp	w0, #0x0
     56c: 54001a0d     	b.le	0x8ac <ltmp0+0x8ac>
     570: 6b0c001f     	cmp	w0, w12
     574: 54001cac     	b.gt	0x908 <ltmp0+0x908>
     578: 6b03027f     	cmp	w19, w3
     57c: 54001d4c     	b.gt	0x924 <ltmp0+0x924>
     580: 7100201f     	cmp	w0, #0x8
     584: 54001aab     	b.lt	0x8d8 <ltmp0+0x8d8>
     588: 6b18019f     	cmp	w12, w24
     58c: 54001dac     	b.gt	0x940 <ltmp0+0x940>
     590: 6b16021f     	cmp	w16, w22
     594: 54000b42     	b.hs	0x6fc <ltmp0+0x6fc>
     598: 2a1003e0     	mov	w0, w16
     59c: 8b20c1a2     	add	x2, x13, w0, sxtw
     5a0: f9400851     	ldr	x17, [x2, #0x10]
     5a4: 6b16019f     	cmp	w12, w22
     5a8: 54000c62     	b.hs	0x734 <ltmp0+0x734>
     5ac: 2a0c03e3     	mov	w3, w12
     5b0: 8b23c1a5     	add	x5, x13, w3, sxtw
     5b4: f90008b1     	str	x17, [x5, #0x10]
     5b8: 11002000     	add	w0, w0, #0x8
     5bc: 11002071     	add	w17, w3, #0x8
     5c0: 6b16001f     	cmp	w0, w22
     5c4: 54000d42     	b.hs	0x76c <ltmp0+0x76c>
     5c8: f9400c50     	ldr	x16, [x2, #0x18]
     5cc: 6b16023f     	cmp	w17, w22
     5d0: 54000e62     	b.hs	0x79c <ltmp0+0x79c>
     5d4: f9000cb0     	str	x16, [x5, #0x18]
     5d8: 0b030020     	add	w0, w1, w3
     5dc: f9401b91     	ldr	x17, [x28, #0x30]
     5e0: 1100100c     	add	w12, w0, #0x4
     5e4: b940023f     	ldr	wzr, [x17]
     5e8: 6b1501ff     	cmp	w15, w21
     5ec: 54fff92d     	b.le	0x510 <ltmp0+0x510>
     5f0: 14000003     	b	0x5fc <ltmp0+0x5fc>
     5f4: 2a1403ef     	mov	w15, w20
     5f8: 2a1303ec     	mov	w12, w19
     5fc: 6b0e01ff     	cmp	w15, w14
     600: 54ffeeca     	b.ge	0x3d8 <ltmp0+0x3d8>
     604: 2a0e03f0     	mov	w16, w14
     608: f94003fd     	ldr	x29, [sp]
     60c: 12801741     	mov	w1, #-0xbb              ; =-187
     610: a90037ea     	stp	x10, x13, [sp]
     614: b90013eb     	str	w11, [sp, #0x10]
     618: 2903bfec     	stp	w12, w15, [sp, #0x1c]
     61c: b90027f0     	str	w16, [sp, #0x24]
     620: 97ff50c8     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     624: d503201f     	nop
     628: f280e39f     	movk	xzr, #0x71c
     62c: f281801f     	movk	xzr, #0xc00
     630: d36419ec     	ubfiz	x12, x15, #28, #7
     634: aa020182     	orr	x2, x12, x2
     638: 11001460     	add	w0, w3, #0x5
     63c: 17fffedd     	b	0x1b0 <ltmp0+0x1b0>
     640: 2a1f03e5     	mov	w5, wzr
     644: 17ffff64     	b	0x3d4 <ltmp0+0x3d4>
     648: 2a1f03e5     	mov	w5, wzr
     64c: 17ffff15     	b	0x2a0 <ltmp0+0x2a0>
     650: 2a1f03e5     	mov	w5, wzr
     654: aa1d03ea     	mov	x10, x29
     658: 29413beb     	ldp	w11, w14, [sp, #0x8]
     65c: f9400bed     	ldr	x13, [sp, #0x10]
     660: b9401bf0     	ldr	w16, [sp, #0x18]
     664: 17ffff0f     	b	0x2a0 <ltmp0+0x2a0>
     668: aa1d03ea     	mov	x10, x29
     66c: 29416beb     	ldp	w11, w26, [sp, #0x8]
     670: f9400bed     	ldr	x13, [sp, #0x10]
     674: 29433bfb     	ldp	w27, w14, [sp, #0x18]
     678: 17fffef7     	b	0x254 <ltmp0+0x254>
     67c: aa1d03ea     	mov	x10, x29
     680: 29416beb     	ldp	w11, w26, [sp, #0x8]
     684: f9400bed     	ldr	x13, [sp, #0x10]
     688: 29433bfb     	ldp	w27, w14, [sp, #0x18]
     68c: 17fffef2     	b	0x254 <ltmp0+0x254>
     690: 6b0e01ff     	cmp	w15, w14
     694: 540028cb     	b.lt	0xbac <ltmp0+0xbac>
     698: 2a1f03ec     	mov	w12, wzr
     69c: 17ffff4f     	b	0x3d8 <ltmp0+0x3d8>
     6a0: 12800361     	mov	w1, #-0x1c              ; =-28
     6a4: f94003fd     	ldr	x29, [sp]
     6a8: f90007ed     	str	x13, [sp, #0x8]
     6ac: 29023beb     	stp	w11, w14, [sp, #0x10]
     6b0: b9001fec     	str	w12, [sp, #0x1c]
     6b4: f90013ea     	str	x10, [sp, #0x20]
     6b8: b9002bef     	str	w15, [sp, #0x28]
     6bc: 97ff50a1     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     6c0: d503201f     	nop
     6c4: f280f71f     	movk	xzr, #0x7b8
     6c8: f281a01f     	movk	xzr, #0xd00
     6cc: 12800361     	mov	w1, #-0x1c              ; =-28
     6d0: f94003fd     	ldr	x29, [sp]
     6d4: f90007ed     	str	x13, [sp, #0x8]
     6d8: 29023beb     	stp	w11, w14, [sp, #0x10]
     6dc: 290333ef     	stp	w15, w12, [sp, #0x18]
     6e0: 29040bf3     	stp	w19, w2, [sp, #0x20]
     6e4: f90017ea     	str	x10, [sp, #0x28]
     6e8: b90033f1     	str	w17, [sp, #0x30]
     6ec: 97ff5095     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     6f0: d503201f     	nop
     6f4: f280fd1f     	movk	xzr, #0x7e8
     6f8: f281c01f     	movk	xzr, #0xe00
     6fc: f94003fd     	ldr	x29, [sp]
     700: 12800361     	mov	w1, #-0x1c              ; =-28
     704: f90003ea     	str	x10, [sp]
     708: 29023beb     	stp	w11, w14, [sp, #0x10]
     70c: b9001bef     	str	w15, [sp, #0x18]
     710: 290433f3     	stp	w19, w12, [sp, #0x20]
     714: f90017ed     	str	x13, [sp, #0x28]
     718: b90037ec     	str	w12, [sp, #0x34]
     71c: f9001fed     	str	x13, [sp, #0x38]
     720: 29095bf0     	stp	w16, w22, [sp, #0x48]
     724: 97ff5087     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     728: d503201f     	nop
     72c: f281041f     	movk	xzr, #0x820
     730: f281e01f     	movk	xzr, #0xf00
     734: f94003fd     	ldr	x29, [sp]
     738: 12800361     	mov	w1, #-0x1c              ; =-28
     73c: f90003ea     	str	x10, [sp]
     740: 29023beb     	stp	w11, w14, [sp, #0x10]
     744: b9001bef     	str	w15, [sp, #0x18]
     748: 290433f3     	stp	w19, w12, [sp, #0x20]
     74c: f90017ed     	str	x13, [sp, #0x28]
     750: 290633f0     	stp	w16, w12, [sp, #0x30]
     754: a903b7f1     	stp	x17, x13, [sp, #0x38]
     758: b9004bf6     	str	w22, [sp, #0x48]
     75c: 97ff5079     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     760: d503201f     	nop
     764: f2810b1f     	movk	xzr, #0x858
     768: f282001f     	movk	xzr, #0x1000
     76c: f94003fd     	ldr	x29, [sp]
     770: 12800361     	mov	w1, #-0x1c              ; =-28
     774: f90003ea     	str	x10, [sp]
     778: 29023beb     	stp	w11, w14, [sp, #0x10]
     77c: 290333ef     	stp	w15, w12, [sp, #0x18]
     780: 290447f3     	stp	w19, w17, [sp, #0x20]
     784: a902b7ed     	stp	x13, x13, [sp, #0x28]
     788: 29075be0     	stp	w0, w22, [sp, #0x38]
     78c: 97ff506d     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     790: d503201f     	nop
     794: f281111f     	movk	xzr, #0x888
     798: f282201f     	movk	xzr, #0x1100
     79c: f94003fd     	ldr	x29, [sp]
     7a0: 12800361     	mov	w1, #-0x1c              ; =-28
     7a4: f90003ea     	str	x10, [sp]
     7a8: 29023beb     	stp	w11, w14, [sp, #0x10]
     7ac: 290333ef     	stp	w15, w12, [sp, #0x18]
     7b0: 290447f3     	stp	w19, w17, [sp, #0x20]
     7b4: a902b7f0     	stp	x16, x13, [sp, #0x28]
     7b8: b9003bf6     	str	w22, [sp, #0x38]
     7bc: 97ff5061     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     7c0: d503201f     	nop
     7c4: f281171f     	movk	xzr, #0x8b8
     7c8: f282401f     	movk	xzr, #0x1200
     7cc: 12800361     	mov	w1, #-0x1c              ; =-28
     7d0: f94003fd     	ldr	x29, [sp]
     7d4: 29023beb     	stp	w11, w14, [sp, #0x10]
     7d8: f90013ea     	str	x10, [sp, #0x20]
     7dc: 290533f1     	stp	w17, w12, [sp, #0x28]
     7e0: a90337ed     	stp	x13, x13, [sp, #0x30]
     7e4: 290847ec     	stp	w12, w17, [sp, #0x40]
     7e8: f90027ea     	str	x10, [sp, #0x48]
     7ec: 290a0be4     	stp	w4, w2, [sp, #0x50]
     7f0: 97ff5054     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     7f4: d503201f     	nop
     7f8: f2811d9f     	movk	xzr, #0x8ec
     7fc: f282601f     	movk	xzr, #0x1300
     800: 12800361     	mov	w1, #-0x1c              ; =-28
     804: 29033beb     	stp	w11, w14, [sp, #0x18]
     808: f90017ea     	str	x10, [sp, #0x28]
     80c: 290633f1     	stp	w17, w12, [sp, #0x30]
     810: a903b7ed     	stp	x13, x13, [sp, #0x38]
     814: 29095bec     	stp	w12, w22, [sp, #0x48]
     818: b90053e2     	str	w2, [sp, #0x50]
     81c: 97ff5049     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     820: d503201f     	nop
     824: f281231f     	movk	xzr, #0x918
     828: f282801f     	movk	xzr, #0x1400
     82c: 12800361     	mov	w1, #-0x1c              ; =-28
     830: f94003fd     	ldr	x29, [sp]
     834: 29023beb     	stp	w11, w14, [sp, #0x10]
     838: 290333f1     	stp	w17, w12, [sp, #0x18]
     83c: a9022bed     	stp	x13, x10, [sp, #0x20]
     840: 29060be4     	stp	w4, w2, [sp, #0x30]
     844: 290743e0     	stp	w0, w16, [sp, #0x38]
     848: 97ff503e     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     84c: d503201f     	nop
     850: f281289f     	movk	xzr, #0x944
     854: f282a01f     	movk	xzr, #0x1500
     858: 12800361     	mov	w1, #-0x1c              ; =-28
     85c: f90007ea     	str	x10, [sp, #0x8]
     860: 29033beb     	stp	w11, w14, [sp, #0x18]
     864: 290433f1     	stp	w17, w12, [sp, #0x20]
     868: f90017ed     	str	x13, [sp, #0x28]
     86c: 29060bf6     	stp	w22, w2, [sp, #0x30]
     870: b9003bf0     	str	w16, [sp, #0x38]
     874: 97ff5033     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     878: d503201f     	nop
     87c: f2812e1f     	movk	xzr, #0x970
     880: f282c01f     	movk	xzr, #0x1600
     884: 12001cdd     	and	w29, w6, #0xff
     888: 12801741     	mov	w1, #-0xbb              ; =-187
     88c: a900b7ea     	stp	x10, x13, [sp, #0x8]
     890: 29033beb     	stp	w11, w14, [sp, #0x18]
     894: 290433ef     	stp	w15, w12, [sp, #0x20]
     898: b9002fe2     	str	w2, [sp, #0x2c]
     89c: 97ff5029     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     8a0: d503201f     	nop
     8a4: f281331f     	movk	xzr, #0x998
     8a8: f282e01f     	movk	xzr, #0x1700
     8ac: f94003fd     	ldr	x29, [sp]
     8b0: 12801741     	mov	w1, #-0xbb              ; =-187
     8b4: a90037ea     	stp	x10, x13, [sp]
     8b8: 29023beb     	stp	w11, w14, [sp, #0x10]
     8bc: 290333ef     	stp	w15, w12, [sp, #0x18]
     8c0: b90023f3     	str	w19, [sp, #0x20]
     8c4: b9002be0     	str	w0, [sp, #0x28]
     8c8: 97ff501e     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     8cc: d503201f     	nop
     8d0: f281389f     	movk	xzr, #0x9c4
     8d4: f283001f     	movk	xzr, #0x1800
     8d8: f94003fd     	ldr	x29, [sp]
     8dc: 12801741     	mov	w1, #-0xbb              ; =-187
     8e0: f90003ea     	str	x10, [sp]
     8e4: 29023beb     	stp	w11, w14, [sp, #0x10]
     8e8: b9001bef     	str	w15, [sp, #0x18]
     8ec: b90027ec     	str	w12, [sp, #0x24]
     8f0: f90017ed     	str	x13, [sp, #0x28]
     8f4: 290683f3     	stp	w19, w0, [sp, #0x34]
     8f8: 97ff5012     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     8fc: d503201f     	nop
     900: f2813e9f     	movk	xzr, #0x9f4
     904: f283201f     	movk	xzr, #0x1900
     908: f94003fd     	ldr	x29, [sp]
     90c: 12801741     	mov	w1, #-0xbb              ; =-187
     910: 2900b3e0     	stp	w0, w12, [sp, #0x4]
     914: 97ff500b     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     918: d503201f     	nop
     91c: f281421f     	movk	xzr, #0xa10
     920: f283401f     	movk	xzr, #0x1a00
     924: f94003fd     	ldr	x29, [sp]
     928: 12801741     	mov	w1, #-0xbb              ; =-187
     92c: 29000ff3     	stp	w19, w3, [sp]
     930: 97ff5004     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     934: d503201f     	nop
     938: f281459f     	movk	xzr, #0xa2c
     93c: f283601f     	movk	xzr, #0x1b00
     940: f94003fd     	ldr	x29, [sp]
     944: 12801741     	mov	w1, #-0xbb              ; =-187
     948: f90003ea     	str	x10, [sp]
     94c: 29023beb     	stp	w11, w14, [sp, #0x10]
     950: b9001bef     	str	w15, [sp, #0x18]
     954: b90027ec     	str	w12, [sp, #0x24]
     958: f90017ed     	str	x13, [sp, #0x28]
     95c: 29064fe0     	stp	w0, w19, [sp, #0x30]
     960: 290763ec     	stp	w12, w24, [sp, #0x38]
     964: 97ff4ff7     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     968: d503201f     	nop
     96c: f2814c1f     	movk	xzr, #0xa60
     970: f283801f     	movk	xzr, #0x1c00
     974: f94003fd     	ldr	x29, [sp]
     978: 12801741     	mov	w1, #-0xbb              ; =-187
     97c: a90037ea     	stp	x10, x13, [sp]
     980: 29023beb     	stp	w11, w14, [sp, #0x10]
     984: 290333f1     	stp	w17, w12, [sp, #0x18]
     988: b90023e2     	str	w2, [sp, #0x20]
     98c: 97ff4fed     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     990: d503201f     	nop
     994: f281511f     	movk	xzr, #0xa88
     998: f283a01f     	movk	xzr, #0x1d00
     99c: 12801741     	mov	w1, #-0xbb              ; =-187
     9a0: a900b7ea     	stp	x10, x13, [sp, #0x8]
     9a4: 29033beb     	stp	w11, w14, [sp, #0x18]
     9a8: 290433f1     	stp	w17, w12, [sp, #0x20]
     9ac: b9002be2     	str	w2, [sp, #0x28]
     9b0: 97ff4fe4     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     9b4: d503201f     	nop
     9b8: f281559f     	movk	xzr, #0xaac
     9bc: f283c01f     	movk	xzr, #0x1e00
     9c0: f94003fd     	ldr	x29, [sp]
     9c4: 12801741     	mov	w1, #-0xbb              ; =-187
     9c8: b90003e3     	str	w3, [sp]
     9cc: b9000be2     	str	w2, [sp, #0x8]
     9d0: 97ff4fdc     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     9d4: d503201f     	nop
     9d8: f281599f     	movk	xzr, #0xacc
     9dc: f283e01f     	movk	xzr, #0x1f00
     9e0: 12801741     	mov	w1, #-0xbb              ; =-187
     9e4: f94003fd     	ldr	x29, [sp]
     9e8: 29023beb     	stp	w11, w14, [sp, #0x10]
     9ec: f90013ea     	str	x10, [sp, #0x20]
     9f0: 290533f1     	stp	w17, w12, [sp, #0x28]
     9f4: f9001bed     	str	x13, [sp, #0x30]
     9f8: 290763ec     	stp	w12, w24, [sp, #0x38]
     9fc: b90043e2     	str	w2, [sp, #0x40]
     a00: 97ff4fd0     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     a04: d503201f     	nop
     a08: f2815f9f     	movk	xzr, #0xafc
     a0c: f284001f     	movk	xzr, #0x2000
     a10: 52800e41     	mov	w1, #0x72               ; =114
     a14: f94003fd     	ldr	x29, [sp]
     a18: f90007e5     	str	x5, [sp, #0x8]
     a1c: b90013e6     	str	w6, [sp, #0x10]
     a20: f9000fe2     	str	x2, [sp, #0x18]
     a24: b90023e3     	str	w3, [sp, #0x20]
     a28: 97ff4fc6     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     a2c: d503201f     	nop
     a30: f281649f     	movk	xzr, #0xb24
     a34: f284201f     	movk	xzr, #0x2100
     a38: f94003fd     	ldr	x29, [sp]
     a3c: 321e13e1     	orr	w1, wzr, #0x7c
     a40: a90017e2     	stp	x2, x5, [sp]
     a44: 29028fe6     	stp	w6, w3, [sp, #0x14]
     a48: b9001fe4     	str	w4, [sp, #0x1c]
     a4c: 97ff4fbd     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     a50: d503201f     	nop
     a54: f281691f     	movk	xzr, #0xb48
     a58: f284401f     	movk	xzr, #0x2200
     a5c: f94003fd     	ldr	x29, [sp]
     a60: 321e13e1     	orr	w1, wzr, #0x7c
     a64: f90003e2     	str	x2, [sp]
     a68: b90017e6     	str	w6, [sp, #0x14]
     a6c: f9000fe5     	str	x5, [sp, #0x18]
     a70: 290413e3     	stp	w3, w4, [sp, #0x20]
     a74: 97ff4fb3     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     a78: d503201f     	nop
     a7c: f2816e1f     	movk	xzr, #0xb70
     a80: f284601f     	movk	xzr, #0x2300
     a84: a94023fd     	ldp	x29, x8, [sp]
     a88: f90003e8     	str	x8, [sp]
     a8c: f9400fe8     	ldr	x8, [sp, #0x18]
     a90: f90007e8     	str	x8, [sp, #0x8]
     a94: 12801741     	mov	w1, #-0xbb              ; =-187
     a98: b9001bea     	str	w10, [sp, #0x18]
     a9c: 29041be3     	stp	w3, w6, [sp, #0x20]
     aa0: 97ff4fa8     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     aa4: d503201f     	nop
     aa8: f281739f     	movk	xzr, #0xb9c
     aac: f284801f     	movk	xzr, #0x2400
     ab0: 2a1f03ec     	mov	w12, wzr
     ab4: aa1f03f0     	mov	x16, xzr
     ab8: b90037e3     	str	w3, [sp, #0x34]
     abc: 2a0c03ef     	mov	w15, w12
     ac0: f90023f0     	str	x16, [sp, #0x40]
     ac4: 14000004     	b	0xad4 <ltmp0+0xad4>
     ac8: 32000bef     	orr	w15, wzr, #0x7
     acc: b90037e0     	str	w0, [sp, #0x34]
     ad0: f90023e2     	str	x2, [sp, #0x40]
     ad4: 12800361     	mov	w1, #-0x1c              ; =-28
     ad8: f94003fd     	ldr	x29, [sp]
     adc: f9000be5     	str	x5, [sp, #0x10]
     ae0: f90013ea     	str	x10, [sp, #0x20]
     ae4: 29051bee     	stp	w14, w6, [sp, #0x28]
     ae8: b90033ef     	str	w15, [sp, #0x30]
     aec: f9001fea     	str	x10, [sp, #0x38]
     af0: 97ff4f94     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     af4: d503201f     	nop
     af8: f2817d9f     	movk	xzr, #0xbec
     afc: f284a01f     	movk	xzr, #0x2500
     b00: 12800121     	mov	w1, #-0xa               ; =-10
     b04: 97ff4f8f     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     b08: d503201f     	nop
     b0c: f281801f     	movk	xzr, #0xc00
     b10: f284c01f     	movk	xzr, #0x2600
     b14: 12800b41     	mov	w1, #-0x5b              ; =-91
     b18: f94003fd     	ldr	x29, [sp]
     b1c: a90097ea     	stp	x10, x5, [sp, #0x8]
     b20: 29039bee     	stp	w14, w6, [sp, #0x1c]
     b24: f90017e2     	str	x2, [sp, #0x28]
     b28: 97ff4f86     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     b2c: d503201f     	nop
     b30: f281849f     	movk	xzr, #0xc24
     b34: f284e01f     	movk	xzr, #0x2700
     b38: 12800661     	mov	w1, #-0x34              ; =-52
     b3c: f94003fd     	ldr	x29, [sp]
     b40: 29023beb     	stp	w11, w14, [sp, #0x10]
     b44: f90013ea     	str	x10, [sp, #0x20]
     b48: 290533f1     	stp	w17, w12, [sp, #0x28]
     b4c: f9001bed     	str	x13, [sp, #0x30]
     b50: b9003be2     	str	w2, [sp, #0x38]
     b54: 97ff4f7b     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     b58: d503201f     	nop
     b5c: f2818a1f     	movk	xzr, #0xc50
     b60: f285001f     	movk	xzr, #0x2800
     b64: 12801741     	mov	w1, #-0xbb              ; =-187
     b68: f94003fd     	ldr	x29, [sp]
     b6c: 29012fec     	stp	w12, w11, [sp, #0x8]
     b70: 97ff4f74     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     b74: d503201f     	nop
     b78: f2818d9f     	movk	xzr, #0xc6c
     b7c: f285201f     	movk	xzr, #0x2900
     b80: f94003fd     	ldr	x29, [sp]
     b84: b94023e8     	ldr	w8, [sp, #0x20]
     b88: b9001fe8     	str	w8, [sp, #0x1c]
     b8c: 12800821     	mov	w1, #-0x42              ; =-66
     b90: a90037ea     	stp	x10, x13, [sp]
     b94: 29023beb     	stp	w11, w14, [sp, #0x10]
     b98: b90023f5     	str	w21, [sp, #0x20]
     b9c: 97ff4f69     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     ba0: d503201f     	nop
     ba4: f281931f     	movk	xzr, #0xc98
     ba8: f285401f     	movk	xzr, #0x2a00
     bac: 2a1f03f1     	mov	w17, wzr
     bb0: 2a0e03f0     	mov	w16, w14
     bb4: 2a1103ec     	mov	w12, w17
     bb8: 17fffe94     	b	0x608 <ltmp0+0x608>
     bbc: aa0003e1     	mov	x1, x0
     bc0: 17fffd62     	b	0x148 <ltmp0+0x148>
     bc4: 14000001     	b	0xbc8 <ltmp0+0xbc8>
     bc8: aa0003e1     	mov	x1, x0
     bcc: 17fffd5f     	b	0x148 <ltmp0+0x148>
     bd0: 12800121     	mov	w1, #-0xa               ; =-10
     bd4: 97ff4f5b     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     bd8: d503201f     	nop
     bdc: f2819a1f     	movk	xzr, #0xcd0
     be0: f285601f     	movk	xzr, #0x2b00
     be4: 12800121     	mov	w1, #-0xa               ; =-10
     be8: 97ff4f56     	bl	0xfffffffffffd4940 <ltmp0+0xfffffffffffd4940>
     bec: d503201f     	nop
     bf0: f2819c9f     	movk	xzr, #0xce4
     bf4: f285801f     	movk	xzr, #0x2c00
     bf8: 14000002     	b	0xc00 <ltmp0+0xc00>
     bfc: 14000001     	b	0xc00 <ltmp0+0xc00>
     c00: aa0003e1     	mov	x1, x0
     c04: 17fffd51     	b	0x148 <ltmp0+0x148>
     c08: aa0003e1     	mov	x1, x0
     c0c: 17fffd4f     	b	0x148 <ltmp0+0x148>
     c10: aa0003e1     	mov	x1, x0
     c14: 17fffd4d     	b	0x148 <ltmp0+0x148>
     c18: 10ffbe88     	adr	x8, 0x3e8 <ltmp0+0x3e8>
     c1c: f9026388     	str	x8, [x28, #0x4c0]
     c20: 17fe3408     	b	0xfffffffffff8dc40 <ltmp0+0xfffffffffff8dc40>
     c24: d2803008     	mov	x8, #0x180              ; =384
     c28: f2a23408     	movk	x8, #0x11a0, lsl #16
     c2c: f2c00028     	movk	x8, #0x1, lsl #32
     c30: d63f0100     	blr	x8
     c34: 17fffd04     	b	0x44 <ltmp0+0x44>
		...
