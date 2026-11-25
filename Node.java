public class Node {
    private Aircraft data;
    private Node next;

    public Node(Aircraft data) {
        this.data = data;
        this.next = null;
    }

    public Aircraft getData() { return data; }
    public void setData(Aircraft data) { this.data = data; }

    public Node getNext() { return next; }
    public void setNext(Node next) { this.next = next; }
}