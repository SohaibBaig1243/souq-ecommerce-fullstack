package com.marwaeltayeb.souq.adapter;

import static com.marwaeltayeb.souq.utils.Constant.LOCALHOST;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.marwaeltayeb.souq.R;
import com.marwaeltayeb.souq.databinding.SearchListItemBinding;
import com.marwaeltayeb.souq.model.Cart;
import com.marwaeltayeb.souq.model.Favorite;
import com.marwaeltayeb.souq.model.History;
import com.marwaeltayeb.souq.model.Product;
import com.marwaeltayeb.souq.storage.LoginUtils;
import com.marwaeltayeb.souq.utils.RequestCallback;
import com.marwaeltayeb.souq.viewmodel.AddFavoriteViewModel;
import com.marwaeltayeb.souq.viewmodel.FromCartViewModel;
import com.marwaeltayeb.souq.viewmodel.RemoveFavoriteViewModel;
import com.marwaeltayeb.souq.viewmodel.ToCartViewModel;
import com.marwaeltayeb.souq.viewmodel.ToHistoryViewModel;

import java.text.DecimalFormat;
import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.SearchViewHolder> {

    private final Context mContext;
    private final List<Product> productList;

    private final AddFavoriteViewModel addFavoriteViewModel;
    private final RemoveFavoriteViewModel removeFavoriteViewModel;
    private final ToCartViewModel toCartViewModel;
    private final FromCartViewModel fromCartViewModel;
    private final ToHistoryViewModel toHistoryViewModel;
    private final SearchAdapterOnClickHandler clickHandler;

    public interface SearchAdapterOnClickHandler {
        void onClick(Product product);
    }

    public SearchAdapter(Context mContext, List<Product> productList, SearchAdapterOnClickHandler clickHandler, FragmentActivity activity) {
        this.mContext = mContext;
        this.productList = productList;
        this.clickHandler = clickHandler;

        ViewModelProvider provider = new ViewModelProvider(activity);
        addFavoriteViewModel = provider.get(AddFavoriteViewModel.class);
        removeFavoriteViewModel = provider.get(RemoveFavoriteViewModel.class);
        toCartViewModel = provider.get(ToCartViewModel.class);
        fromCartViewModel = provider.get(FromCartViewModel.class);
        toHistoryViewModel = provider.get(ToHistoryViewModel.class);
    }

    @NonNull
    @Override
    public SearchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int i) {
        SearchListItemBinding searchListItemBinding =
                DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.search_list_item, parent, false);
        return new SearchViewHolder(searchListItemBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchViewHolder holder, int position) {
        Product currentProduct = productList.get(position);
        holder.bind(currentProduct);
    }

    @Override
    public int getItemCount() {
        return productList == null ? 0 : productList.size();
    }

    // --- START OF FIX ---
    /**
     * Clears the data from the adapter and notifies the RecyclerView.
     */
    public void clear() {
        if (productList != null) {
            int size = productList.size();
            productList.clear();
            // Notify the adapter that the items have been removed
            notifyItemRangeRemoved(0, size);
        }
    }
    // --- END OF FIX ---


    @Override
    public int getItemViewType(int position) {
        return position;
    }

    class SearchViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private final SearchListItemBinding binding;

        private SearchViewHolder(SearchListItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            // Set click listeners
            itemView.setOnClickListener(this);
            binding.imgFavourite.setOnClickListener(this);
            binding.imgCart.setOnClickListener(this);
            binding.addToCart.setOnClickListener(this);
        }

        void bind(Product product) {
            binding.txtProductName.setText(product.getProductName());

            DecimalFormat formatter = new DecimalFormat("#,###,###");
            String formattedPrice = formatter.format(product.getProductPrice());
            binding.txtProductPrice.setText(formattedPrice + " EGP");

            String imageUrl = LOCALHOST + product.getProductImage().replaceAll("\\\\", "/");
            Glide.with(mContext)
                    .load(imageUrl)
                    .into(binding.imgProductImage);

            // Set active state if needed
            if (product.isFavourite() == 1) {
                binding.imgFavourite.setImageResource(R.drawable.ic_favorite_pink);
            } else {
                binding.imgFavourite.setImageResource(R.drawable.ic_favorite_border);
            }

            if (product.isInCart() == 1) {
                binding.imgCart.setImageResource(R.drawable.ic_shopping_cart_green);
            } else {
                binding.imgCart.setImageResource(R.drawable.ic_add_shopping_cart);
            }
        }

        @Override
        public void onClick(View v) {
            int position = getBindingAdapterPosition();
            if (position == RecyclerView.NO_POSITION) {
                return;
            }
            Product currentProduct = productList.get(position);
            int viewId = v.getId();

            // Check if the whole item view was clicked
            if (v == itemView) {
                clickHandler.onClick(currentProduct);
                insertProductToHistory(currentProduct);
            } else if (viewId == R.id.imgFavourite) {
                toggleFavourite(currentProduct);
            } else if (viewId == R.id.imgCart) {
                toggleProductsInCart(currentProduct);
            } else if (viewId == R.id.addToCart) {
                addToCart(currentProduct);
            }
        }

        private void toggleFavourite(Product currentProduct) {
            if (!LoginUtils.getInstance(mContext).isLoggedIn()) {
                showSnackBar("You must be logged in to add to favorites");
                return;
            }

            if (currentProduct.isFavourite() != 1) {
                binding.imgFavourite.setImageResource(R.drawable.ic_favorite_pink);
                insertFavoriteProduct(currentProduct, () -> currentProduct.setIsFavourite(true));
                showSnackBar("Bookmark Added");
            } else {
                binding.imgFavourite.setImageResource(R.drawable.ic_favorite_border);
                deleteFavoriteProduct(currentProduct, () -> currentProduct.setIsFavourite(false));
                showSnackBar("Bookmark Removed");
            }
        }

        private void toggleProductsInCart(Product currentProduct) {
            if (!LoginUtils.getInstance(mContext).isLoggedIn()) {
                showSnackBar("You must be logged in to manage your cart");
                return;
            }

            if (currentProduct.isInCart() != 1) {
                binding.imgCart.setImageResource(R.drawable.ic_shopping_cart_green);
                insertToCart(currentProduct, () -> currentProduct.setIsInCart(true));
                showSnackBar("Added To Cart");
            } else {
                binding.imgCart.setImageResource(R.drawable.ic_add_shopping_cart);
                deleteFromCart(currentProduct, () -> currentProduct.setIsInCart(false));
                showSnackBar("Removed From Cart");
            }
        }

        private void addToCart(Product currentProduct) {
            if (!LoginUtils.getInstance(mContext).isLoggedIn()) {
                showSnackBar("You must be logged in to add to your cart");
                return;
            }

            if (currentProduct.isInCart() != 1) {
                binding.imgCart.setImageResource(R.drawable.ic_shopping_cart_green);
                insertToCart(currentProduct, () -> currentProduct.setIsInCart(true));
                showSnackBar("Added To Cart");
            } else {
                showSnackBar("Product is already in your cart");
            }
        }

        private void showSnackBar(String text) {
            Snackbar.make(itemView, text, Snackbar.LENGTH_SHORT).show();
        }

        private void insertFavoriteProduct(Product product, RequestCallback callback) {
            Favorite favorite = new Favorite(LoginUtils.getInstance(mContext).getUserInfo().getId(), product.getProductId());
            addFavoriteViewModel.addFavorite(favorite, callback);
        }

        private void deleteFavoriteProduct(Product product, RequestCallback callback) {
            removeFavoriteViewModel.removeFavorite(LoginUtils.getInstance(mContext).getUserInfo().getId(), product.getProductId(), callback);
        }

        private void insertToCart(Product product, RequestCallback callback) {
            Cart cart = new Cart(LoginUtils.getInstance(mContext).getUserInfo().getId(), product.getProductId());
            toCartViewModel.addToCart(cart, callback);
        }

        private void deleteFromCart(Product product, RequestCallback callback) {
            fromCartViewModel.removeFromCart(LoginUtils.getInstance(mContext).getUserInfo().getId(), product.getProductId(), callback);
        }

        private void insertProductToHistory(Product product) {
            if (!LoginUtils.getInstance(mContext).isLoggedIn()) return;
            History history = new History(LoginUtils.getInstance(mContext).getUserInfo().getId(), product.getProductId());
            toHistoryViewModel.addToHistory(history);
        }
    }
}
