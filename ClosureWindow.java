public class ClosureWindow {
	private int startTick;
	private int endTick;
	
	public ClosureWindow(int start,int end){
	 	if(start<0||end<=start){
	 		throw new IllegalArgumentException("invalid closure");
	 	}
	 	startTick=start;
	 	endTick=end;
	}
	public boolean contains(int tick){return startTick<=tick&&tick<endTick;}
}