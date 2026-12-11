import { Avatar, Box, Breadcrumbs, Button, CircularProgress, Grid, Paper, Typography } from '@mui/material';
import { Link, useNavigate, useParams } from 'react-router';
import { ArrowBack } from '@mui/icons-material';
import useBooksDetails from '../../../hooks/books/useBooksDetails';
const BookDetailsPage = () => {
  const navigate = useNavigate();
  const { id } = useParams();
  const { bookDetails } = useBooksDetails(id);

  if (!bookDetails) {
    return <Box className='progress-box'><CircularProgress/></Box>;
  }

  return (
    <Box>
      <Breadcrumbs aria-label='breadcrumb' sx={{ mb: 3 }}>
        <Link to='/books' style={{ textDecoration: 'none', color: 'inherit' }}
              onMouseEnter={e => (e.currentTarget.style.textDecoration = 'underline')}
              onMouseLeave={e => (e.currentTarget.style.textDecoration = 'none')}
        >
          Books
        </Link>
        <Typography color='text.primary'>{bookDetails.name}</Typography>
      </Breadcrumbs>

      <Paper elevation={2} sx={{ p: 4, borderRadius: 4 }}>
        <Grid container spacing={4}>
          <Grid size={{ xs: 12, md: 3 }}>
            <Box sx={{
              display: 'flex',
              justifyContent: 'center',
              mb: 4,
              bgcolor: 'background.paper',
              p: 3,
              borderRadius: 3,
              boxShadow: 1
            }}>
              <Avatar
                src='/placeholder-product.jpg'
                variant='rounded'
                sx={{ width: '100%', height: 'auto', objectFit: 'contain' }}
              />
            </Box>
          </Grid>

          <Grid size={{ xs: 12, md: 9 }}>
            <Box sx={{ mb: 3 }}>
              <Typography variant='h3' gutterBottom sx={{ fontWeight: 600 }}>
                {bookDetails.name}
              </Typography>

              <Typography variant='h4' color='primary.main' sx={{ mb: 3 }}>
                {bookDetails.category}
              </Typography>

              <Typography variant='subtitle1' sx={{ mb: 3 }}>
                {bookDetails.state} 
              </Typography>

              <Typography variant='body1' sx={{ mb: 3 }}>
                {bookDetails.availableCopies} piece(s) available
              </Typography>
              <Typography variant='body1' sx={{ mb: 3 }}>
                {bookDetails.rented}
              </Typography>
            </Box>
          </Grid>

          <Grid size={12} sx={{ display: 'flex', justifyContent: 'flex-end' }}>
            <Button variant='outlined' startIcon={<ArrowBack/>} onClick={() => navigate('/books')}>
              Back to Books
            </Button>
          </Grid>
        </Grid>
      </Paper>
    </Box>
  );
};

export default BookDetailsPage;