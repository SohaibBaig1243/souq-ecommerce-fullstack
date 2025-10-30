package com.marwaeltayeb.souq.adapter;

import static com.marwaeltayeb.souq.utils.Constant.LOCALHOST;
import static com.marwaeltayeb.souq.utils.Utils.shareProduct;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.paging.PagedListAdapter;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.marwaeltayeb.souq.R;
import com.marwaeltayeb.souq.databinding.ProductListItemBinding;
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

public class ProductAdapter extends PagedListAdapter<Product, ProductAdapter.ProductViewHolder> {

    private final Context mContext;
    private final AddFavoriteViewModel addFavoriteViewModel;
    private final RemoveFavoriteViewModel removeFavoriteViewModel;
    private final ToCartViewModel toCartViewModel;
    private final FromCartViewModel fromCartViewModel;
    private final ToHistoryViewModel toHistoryViewModel;

    private final ProductAdapterOnClickHandler clickHandler;

    public interface ProductAdapterOnClickHandler {
        void onClick(Product product);
    }

    public ProductAdapter(Context mContext, ProductAdapterOnClickHandler clickHandler) {
        super(DIFF_CALLBACK);
        this.mContext = mContext;
        this.clickHandler = clickHandler;

        ViewModelProvider provider = new ViewModelProvider((FragmentActivity) mContext);
        addFavoriteViewModel = provider.get(AddFavoriteViewModel.class);
        removeFavoriteViewModel = provider.get(RemoveFavoriteViewModel.class);
        toCartViewModel = provider.get(ToCartViewModel.class);
        fromCartViewModel = provider.get(FromCartViewModel.class);
        toHistoryViewModel = provider.get(ToHistoryViewModel.class);
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int i) {
        ProductListItemBinding productListItemBinding = DataBindingUtil.inflate(
                LayoutInflater.from(parent.getContext()), R.layout.product_list_item, parent, false
        );
        return new ProductViewHolder(productListItemBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        final Product product = getItem(position);
        holder.bind(product);
    }

    private static final DiffUtil.ItemCallback<Product> DIFF_CALLBACK = new DiffUtil.ItemCallback<Product>() {
        @Override
        public boolean areItemsTheSame(@NonNull Product oldProduct, @NonNull Product newProduct) {
            return oldProduct.getProductId() == newProduct.getProductId();
        }

        @SuppressLint("DiffUtilEquals")
        @Override
        public boolean areContentsTheSame(@NonNull Product oldProduct, @NonNull Product newProduct) {
            return oldProduct.equals(newProduct);
        }
    };

    class ProductViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final ProductListItemBinding binding;

        private ProductViewHolder(ProductListItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            itemView.setOnClickListener(this);
            binding.imgFavourite.setOnClickListener(this);
            binding.imgCart.setOnClickListener(this);
        }

        void bind(Product product) {
            if (product == null) {
                return;
            }

            String productName = product.getProductName();
            binding.txtProductName.setText(productName);

            DecimalFormat formatter = new DecimalFormat("#,###,###");
            String formattedPrice = formatter.format(product.getProductPrice());
            binding.txtProductPrice.setText(formattedPrice + " RS");

// ... inside bind() method
            String imagePath = product.getProductImage();
            String imageUrl = "";

// In ProductAdapter.java, inside the bind() method
            if (imagePath != null && !imagePath.isEmpty()) {
                // FIX: Use replaceAll to replace ALL backslashes with forward slashes.
                // The backslash is a special character in regex, so it needs to be escaped.
                imageUrl = LOCALHOST + imagePath.replaceAll("\\\\", "/");
            }

            Log.d("ProductAdapter", "Loading Image URL: " + imageUrl);

            Glide.with(mContext)
                    .load(imageUrl)
                    .error(R.drawable.ic_error)
                    .into(binding.imgProductImage);
            final String finalImageUrl = imageUrl;
            binding.imgShare.setOnClickListener(v -> shareProduct(mContext, productName, finalImageUrl));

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
            if (position == RecyclerView.NO_POSITION) return;

            Product product = getItem(position);
            if (product == null) return;

            int viewId = v.getId();
            if (viewId == R.id.card_view) {
                clickHandler.onClick(product);
                insertProductToHistory(product);
            } else if (viewId == R.id.imgFavourite) {
                toggleFavourite(product, position);
            } else if (viewId == R.id.imgCart) {
                toggleProductsInCart(product, position);
            }
        }

        private void toggleFavourite(Product product, int position) {
            if (product.isFavourite() != 1) {
                binding.imgFavourite.setImageResource(R.drawable.ic_favorite_pink);
                insertFavoriteProduct(product, () -> {
                    product.setIsFavourite(true);
                    notifyItemChanged(position);
                });
                showSnackBar("Bookmark Added");
            } else {
                binding.imgFavourite.setImageResource(R.drawable.ic_favorite_border);
                deleteFavoriteProduct(product, () -> {
                    product.setIsFavourite(false);
                    notifyItemChanged(position);
                });
                showSnackBar("Bookmark Removed");
            }
        }

        private void toggleProductsInCart(Product product, int position) {
            if (product.isInCart() != 1) {
                binding.imgCart.setImageResource(R.drawable.ic_shopping_cart_green);
                insertToCart(product, () -> {
                    product.setIsInCart(true);
                    notifyItemChanged(position);
                });
                showSnackBar("Added To Cart");
            } else {
                binding.imgCart.setImageResource(R.drawable.ic_add_shopping_cart);
                deleteFromCart(product, () -> {
                    product.setIsInCart(false);
                    notifyItemChanged(position);
                });
                showSnackBar("Removed From Cart");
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
            History history = new History(LoginUtils.getInstance(mContext).getUserInfo().getId(), product.getProductId());
            toHistoryViewModel.addToHistory(history);
        }
    }
}
