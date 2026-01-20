1. saca id proceso java, id util para uso de jcmd <PID_de_Java>
jps -l
 
2. tomamos el pid diferente al paso 1 con cpu elevado y lo convertimos en hexadecimal
printf "0x%x\n" 31549
 
3. buscamos el pid en hexadecimal con jcmd
jcmd <PID_de_Java> Thread.print | grep -A 100 "nid=<PDI_en_hexadecimal>"
jcmd 63 Thread.print | grep -A 100 "nid=0x3c7"