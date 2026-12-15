class PrimeNumberTest{
    public static void main(String[] args) {
        boolean isFlag = true;
        int count = 0;
        long start = System.currentTimeMillis();

        for(int i = 2; i <= 100000; i++){
            // for(int j = 2; j <= i - 1; j++) {
            // 优化二
             for(int j = 2; j <=Math.sqrt(i); j++) {
                if(i%j == 0) {
                    isFlag = false;
                    break; // 优化一
                }
            }

            if(isFlag){
                // System.out.println(i);
                count++;
            }
            // 重置isFlag
            isFlag = true;
        }

        long end = System.currentTimeMillis();
        System.out.println("质数的个数为：" + count);
        System.out.println("所花费时间：" + (end - start) + "毫秒");
    }
}