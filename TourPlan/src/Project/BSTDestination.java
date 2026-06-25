package Project;

public class BSTDestination {



    Destination root;

    public void insert(int id, String name, double rating){

        root = insertRec(root, id, name, rating);
    }

    private Destination insertRec(
            Destination root,
            int id,
            String name,
            double rating){

        if(root == null){

            return new Destination(id, name, rating);
        }

        if(id < root.id){

            root.left = insertRec(root.left, id, name, rating);
        }

        else if(id > root.id){

            root.right = insertRec(root.right, id, name, rating);
        }

        return root;
    }

    public void inorder(){

        inorderRec(root);
    }

    private void inorderRec(Destination root){

        if(root != null){

            inorderRec(root.left);

            System.out.println(
                    "ID: " + root.id +
                    " | Name: " + root.name +
                    " | Rating: " + root.rating
            );

            inorderRec(root.right);
        }
    }

    public Destination search(int id){

        return searchRec(root, id);
    }

    private Destination searchRec(Destination root, int id){

        if(root == null || root.id == id){

            return root;
        }

        if(id < root.id){

            return searchRec(root.left, id);
        }

        return searchRec(root.right, id);
    }

    public Destination searchByName(String name){

        return searchByNameRec(root, name);
    }

    private Destination searchByNameRec(Destination root, String name){

        if(root == null){

            return null;
        }

        if(root.name.equalsIgnoreCase(name)){

            return root;
        }

        Destination leftSearch = searchByNameRec(root.left, name);

        if(leftSearch != null){

            return leftSearch;
        }

        return searchByNameRec(root.right, name);
    }

    public void delete(int id) {
        root = deleteRec(root, id);
    }

    private Destination deleteRec(Destination root, int id) {
        if (root == null) {
            return null;
        }

        if (id < root.id) {
            root.left = deleteRec(root.left, id);
        } else if (id > root.id) {
            root.right = deleteRec(root.right, id);
        } else {
            if (root.left == null) {
                return root.right;
            } else if (root.right == null) {
                return root.left;
            }

            Destination successor = minValueNode(root.right);
            root.id = successor.id;
            root.name = successor.name;
            root.rating = successor.rating;

            root.right = deleteRec(root.right, successor.id);
        }
        return root;
    }

    private Destination minValueNode(Destination root) {
        Destination current = root;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    public boolean updateRating(int id, double rating) {
        Destination dest = search(id);
        if (dest != null) {
            dest.rating = rating;
            return true;
        }
        return false;
    }
}