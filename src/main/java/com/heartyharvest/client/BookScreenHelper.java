package com.heartyharvest.client;

/** Where things go when the recipe book is open: the book on the left, the window next to it (like vanilla). */
final class BookScreenHelper {
    private BookScreenHelper() {}

    static int windowLeft(int screenWidth, int imageWidth, boolean bookOpen) {
        if (!bookOpen) return (screenWidth - imageWidth) / 2;
        int bookX = Math.max(32, (screenWidth - RecipeBookPanel.WIDTH - 2 - imageWidth) / 2);
        return bookX + RecipeBookPanel.WIDTH + 2;
    }

    static int bookLeft(int windowLeft) {
        return windowLeft - RecipeBookPanel.WIDTH - 2;
    }
}
