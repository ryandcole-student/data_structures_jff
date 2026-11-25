public class ArrivalHoldingQueue {

    private Node head;
    private Node tail;            // implementation detail: O(1) enqueue
    private int size;
    private int capacity;
    private ArrivalProcessingStation station;
    private ArrivalHoldingQueue alternate;
    private String category;
    private String name;

    /**
     * @param name       descriptive name of this holding queue
     * @param capacity   max number of aircraft this queue can hold
     * @param category   aircraft category this queue serves
     * @param stationId  id used to build the associated processing station
     * @param alternate  fallback queue if this one is full (may be null)
     */
    public ArrivalHoldingQueue(String name,
                               int capacity,
                               String category,
                               int serviceTicks,
                               ArrivalHoldingQueue alternate) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be > 0");
        }
        this.name       = name;
        this.capacity   = capacity;
        this.category   = category;
        this.alternate  = alternate;
        this.station    = new ArrivalProcessingStation(); // adjust if needed
        this.station.configure(serviceTicks);
        this.head       = null;
        this.tail       = null;
        this.size       = 0;
    }

    /** Adds an aircraft to the rear of the queue. */
    public void enqueue(Aircraft aircraft) {
        if (aircraft == null) {
            throw new IllegalArgumentException("aircraft cannot be null");
        }
        if (isFull()) {
            throw new IllegalStateException(
                "ArrivalHoldingQueue '" + name + "' is at capacity (" + capacity + ")");
        }
        Node newNode = new Node(aircraft);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.setNext(newNode);
            tail = newNode;
        }
        size++;
    }

    /** Removes and returns the aircraft at the front, or null if empty. */
    public Aircraft dequeue() {
        if (isEmpty()) {
            return null;
        }
        Aircraft data = head.getData();
        head = head.getNext();
        if (head == null) {
            tail = null;
        }
        size--;
        return data;
    }

    public boolean isEmpty() { return size == 0; }

    public boolean isFull() { return size >= capacity; }

    public int getSize() { return size; }

    public int getCapacity() { return capacity; }

    public String getCategory() { return category; }

    public ArrivalProcessingStation getStation() { return station; }

    public ArrivalHoldingQueue getAlternate() { return alternate; }

    public void setAlternate(ArrivalHoldingQueue alternate) {
        this.alternate = alternate;
    }

    public String getName()     { return name; }
}